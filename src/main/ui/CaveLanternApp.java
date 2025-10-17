package ui;

import model.*;
import java.awt.Point;
import java.util.Scanner;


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

    // MODIFIES: this (may change cave state)
    // EFFECTS: parses the command and calls model methods, prints results.
    private void handle(String line) {
        if (line.isEmpty()) {
            return;
        }
        String lc = line.toLowerCase();

        if (lc.equals("quit")) {
            running = false;
            return;
        }
        if (lc.equals("help")) {
            printHelp();
            return;
        }
        if (lc.equals("status")) {
            printStatus();
            return;
        }
        if (lc.equals("look")) {
            printVisible();
            return;
        }
        if (lc.startsWith("move ")) {
            String dirText = line.substring(5).trim(); // keep original case for enum mapping
            Direction d = parseDirection(dirText);
            if (d == null) {
                System.out.println("Use: move N|S|E|W or NORTH|SOUTH|EAST|WEST");
                return;
            }
            boolean moved = cave.movePlayer(d);
            System.out.println(moved ? "Moved." : "Blocked.");
            return;
        }

        if (lc.equals("torch")) {
            // Place torch at current player tile (simple MVP rule)
            Point here = cave.getPlayer().getPos();
            boolean ok = cave.placeTorch(here);
            System.out.println(ok ? "Placed torch." : "Could not place torch (need torch item and FLOOR tile).");
            return;
        }

        if (lc.startsWith("refuel ")) {
            String amtText = line.substring(7).trim();
            int amount = parseIntSafe(amtText);
            if (amount < 0) {
                System.out.println("Use: refuel <non-negative amount>");
                return;
            }
            boolean ok = cave.getPlayer().refuelLantern(amount);
            System.out.println(ok ? "Refueled." : "Refuel failed (not enough fuel?).");
            return;
        }

        if (lc.equals("tick")) {
            cave.tickAll();
            System.out.println("Time advanced to " + cave.getTime() + ".");
            return;
        }

        if (lc.startsWith("checkpoint add ")) {
            String name = line.substring("checkpoint add ".length()).trim();
            boolean ok = cave.addCheckpoint(name);
            System.out.println(ok ? "Checkpoint added." : "Checkpoint failed (need visited tile and unique name).");
            return;
        }

        if (lc.equals("checkpoints")) {
            cave.listCheckpoints().forEach(c ->
                    System.out.printf("- %s @ (%d,%d)%n", c.getName(), c.getPosition().x, c.getPosition().y));
            return;
        }

        System.out.println("Unknown command. Type 'help' to see commands.");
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

    // EFFECTS: Prints brief help text. 
    private void printHelp() {
        System.out.println(
                "Commands:\n" 
                +
                "  status                          - show position, lantern, inventory\n" 
                +
                "  look                            - show how many tiles are visible\n" 
                +
                "  move N|S|E|W (or NORTH|SOUTH|EAST|WEST)\n" 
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
                "  help                            - show this help\n" 
                +
                "  quit                            - exit\n"
        );
    }





}

