package ui;

import model.*;
import java.awt.Point;
import java.util.Scanner;
import persistence.CaveWriter;
import persistence.CaveReader;


public final class CaveLanternApp {
    private final Scanner in = new Scanner(System.in);
    private Cave cave;
    private boolean running;

    // EFFECTS: Initializes the world and runs a loop until the user types quit
    public void run() {
        initWorld();
        running = true;
        printHelp();
        while (running) {
            System.out.print(">");
            String line = in.nextLine().trim();
            handle(line);
        }
        System.out.println("Game Over");
        
    }
    
    // MODIFIES: this
    // EFFECTS: builds a tiny demo map and creates a player with a lantern and inventory
    private void initWorld() {
        TileKind wall = TileKind.WALL;
        TileKind floor = TileKind.FLOOR;

        TileKind[][] tiles = new TileKind[][] {
            {wall,wall,wall,wall,wall,wall,wall,wall,wall,wall,wall},
            {wall,floor,floor,floor,floor,floor,floor,floor,floor,floor,wall},
            {wall,floor,wall,wall,floor,floor,floor,wall,floor,floor,wall},
            {wall,floor,floor,floor,floor,wall,floor,floor,floor,floor,wall},
            {wall,floor,floor,floor,floor,floor,floor,floor,wall,floor,wall},
            {wall,floor,floor,floor,floor,floor,floor,floor,floor,floor,wall},
            {wall,wall,wall,wall,wall,wall,wall,wall,wall,wall,wall}
        };

        Inventory inv = new Inventory();
        inv.addFuel(50);
        inv.addTorch(3);

        LightSource lantern = new LightSource(true, null, 80, 40, 1, true);
        Player player = new Player(new Point(2, 2),lantern, inv);

        cave = new Cave(tiles, player);
    }

    @SuppressWarnings(value = { "" })
    // MODIFIES: this (may change cave state)
    // EFFECTS: routes a command to a small handler; keeps this method short for checkstyle
    private void handle(String line) {
        if (line == null) {
            return;
        }
        line = line.trim();
        if (line.isEmpty()) {
            return;
        }
        String[] parts = line.split("\\s+", 3);
        String cmd = parts[0].toLowerCase();
        switch (cmd) {
            case "quit": running = false; 
            break;
            case "help": printHelp(); 
            break;
            case "status": printStatus(); 
            break;
            case "look": printVisible(); 
            break;
            case "move": handleMove(parts.length > 1 ? parts[1] : ""); 
            break;
            case "torch": handleTorch(); 
            break;
            case "refuel": handleRefuel(parts.length > 1 ? parts[1] : "");
            break;
            case "tick": handleTick(); 
            break;
            case "checkpoint": handleCheckpoint(parts); 
            break;
            case "checkpoints": handleCheckpoints(); 
            break;
            case "save": handleSave(parts.length > 1 ? parts[1] : ""); 
            break;
            case "load": handleLoad(parts.length > 1 ? parts[1] : ""); 
            break;
            default: System.out.println("Unknown command. Type 'help'."); 
            break;
        }
    }

    // REQUIRES: dirText != null
    // MODIFIES: this
    // EFFECTS: parses a direction; if invalid prints usage; otherwise tries to move the
    //          player one tile and prints "Moved." or "Blocked."
    private void handleMove(String dirText) {
        Direction d = parseDirection(dirText);
        if (d == null) {
            System.out.println("Use: move N|S|E|W or NORTH|SOUTH|EAST|WEST");
            return;
        }
        boolean moved = cave.movePlayer(d);
        System.out.println(moved ? "Moved." : "Blocked.");
    }

    // MODIFIES: cave (consumes a torch from inventory if available and adds a torch to the world)
    // EFFECTS: attempts to place a torch at the player's current tile; prints result
    private void handleTorch() {
        Point here = cave.getPlayer().getPos();
        boolean ok = cave.placeTorch(here);
        System.out.println(ok ? "Placed torch."
                : "Could not place torch (need torch item and FLOOR tile).");
    }

    // REQUIRES: amtText != null
    // MODIFIES: cave (player's inventory fuel may decrease; lantern intensity/lit may increase)
    // EFFECTS: parses amount; on valid non-negative amount tries to refuel the lantern and prints result;
    //          on invalid input prints usage
    private void handleRefuel(String amtText) {
        int amount = parseIntSafe(amtText);
        if (amount < 0) {
            System.out.println("Use: refuel <non-negative amount>");
            return;
        }
        boolean ok = cave.getPlayer().refuelLantern(amount);
        System.out.println(ok ? "Refueled." : "Refuel failed (not enough fuel?).");
    }

    // MODIFIES: cave (advances time; ticks lantern and all torches)
    // EFFECTS: advances the world by one tick and prints the new time
    private void handleTick() {
        cave.tickAll();
        System.out.println("Time advanced to " + cave.getTime() + ".");
    }

    // REQUIRES: parts != null
    // MODIFIES: cave (may add a checkpoint if rules are satisfied)
    // EFFECTS: supports "checkpoint add <name>"; validates input and prints result or usage
    private void handleCheckpoint(String[] parts) {
        // supports "checkpoint add <name>"
        if (parts.length >= 2 && parts[1].equalsIgnoreCase("add")) {
            String name = (parts.length == 3) ? parts[2].trim() : "";
            if (name.isBlank()) {
                System.out.println("Use: checkpoint add <name>");
                return;
            }
            boolean ok = cave.addCheckpoint(name);
            System.out.println(ok ? "Checkpoint added."
                    : "Checkpoint failed (need visited tile and unique name).");
        } else {
            System.out.println("Use: checkpoint add <name>");
        }
    }

    // EFFECTS: prints all checkpoints (name and position)
    private void handleCheckpoints() {
        cave.listCheckpoints().forEach(c ->
                System.out.printf("- %s @ (%d,%d)%n",
                    c.getName(), c.getPosition().x, c.getPosition().y));
    }

    // MODIFIES: filesystem (writes JSON file to ./data); does not modify model state
    // EFFECTS: if name is non-blank, saves the current cave state to ./data/<name>.json and prints result;
    //          otherwise prints usage; prints an error message if an exception occurs
    private void handleSave(String name) {
        if (name == null || name.isBlank()) {
            System.out.println("Use: save <name>");
            return;
        }
        String path = "./data/" + (name.endsWith(".json") ? name : name + ".json");
        try {
            new CaveWriter(path).write(cave);
            System.out.println("Saved to " + path);
        } catch (Exception e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    // MODIFIES: this (replaces the 'cave' field), filesystem (reads JSON file from ./data)
    // EFFECTS: if name is non-blank, loads world from ./data/<name>.json into 'cave' and prints result;
    //          otherwise prints usage; prints an error message if an exception occurs
    private void handleLoad(String name) {
        if (name == null || name.isBlank()) {
            System.out.println("Use: load <name>");
            return;
        }
        String path = "./data/" + (name.endsWith(".json") ? name : name + ".json");
        try {
            cave = new CaveReader(path).read();  // replace current world
            System.out.println("Loaded from " + path);
        } catch (Exception e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }

    // EFFECTS: Prints current player status
    private void printStatus() {
        Player p = cave.getPlayer();
        System.out.printf("Pos=(%d,%d) Lantern=%d Torches=%d Fuel=%d Time=%d%n",
                p.getPos().x, p.getPos().y,
                p.getLantern().getIntensity(),
                p.getInventory().getTorchCount(),
                p.getInventory().getFuelUnits(),
                cave.getTime());
    }
    
    // EFFECTS: Prints the count of visible tiles
    private void printVisible() {
        int count = cave.visibleNow().size();
        System.out.println("Visible tiles: " + count);
    }

    // EFFECTS: Parses direction name to allow for short ot long name; returns null on failure
    private Direction parseDirection(String s) {
        String t = s.trim().toUpperCase();
        // allow short forms
        if (t.equals("N")) { 
            t = "NORTH";
        } else if (t.equals("S")) {
            t = "SOUTH";
        } else if (t.equals("E")) {
            t = "EAST";
        } else if (t.equals("W")) {
            t = "WEST";
        }
        try {
            return Direction.valueOf(t);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }   

    // EFFECTS: Parse an int or returns -1 or error
    private int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return -1;
        }
    }

    @SuppressWarnings(value = { "" })
    // EFFECTS: Prints brief help text. 
    private void printHelp() {
        System.out.println(
                "Commands:\n" 
                +
                "  status                          - show position, lantern, inventory\n" 
                +
                "  look                            - show how many tiles are visible\n" 
                +
                "  move                            - N|S|E|W (or NORTH|SOUTH|EAST|WEST)\n" 
                +
                "  torch                           - place a torch at your current tile\n" 
                +
                "  refuel <amount>                 - use inventory fuel to refuel lantern\n" 
                +
                "  tick                            - advance time by one tick\n" 
                +
                "  checkpoint add <name>           - create a checkpoint here\n" 
                +
                "  checkpoints                     - list checkpoints\n" 
                +
                "  save <name>                     - save world to .data/<name>.json\n"
                +
                "  load<name>                      - load world from .data/<name>.json\n"
                +
                "  help                            - show this help\n" 
                +
                "  quit                            - exit\n"
        );
    }
}

