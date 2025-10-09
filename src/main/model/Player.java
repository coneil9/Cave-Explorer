package model;

import java.awt.Point;

// The player: position, lantern on player, and inventory

public class Player {
    private Point pos;
    private final LightSource lantern;
    private final Inventory inv;
    
    // REQUIRES: pos != null; lantern != null, inv != null
    // EFFECTS: constructs a player a pos with the given lantern and inventory.
    public Player(Point pos, LightSource lantern, Inventory inv) {
        this.pos = new Point(pos);
        this.lantern = lantern;
        this.inv = inv;
    }   

    // MODIFIES: this
    // EFFECTS: attempts to move tile in direction d. If Cave.isPassable(target) is true,
    //          updates position and returns true; otherwise returns false and does not move.
    public boolean move(Direction d, Cave cave){
        Point p = new Point(pos);
        switch (d) {
            case NORTH: p.translate(0, -1);
            case SOUTH: p.translate(0, 1);
            case EAST: p.translate(1, 0);
            case WEST: p.translate(-1, 0);
        }
        if (cave.isPassable(p)) {
            pos = p; 
            return true;
        }
        return false;
    }

    // REQUIRES: amount >= 0
    // MODIFIES: this
    // EFFECTS: if inv.useFuel(amount) then lantern.relight(amount) and returns true; else returns false.
    public boolean refuelLantern(int amount) {
        if (amount < 0)
            return false;
        if (inv.useFuel(amount)) {
            lantern.relight(amount);
            return true;
        }
        return false;
    } 

public Point getPos() {
    return new Point(pos);
}

public Inventory getInventory() {
    return inv;
}

public LightSource getLantern() {
    return lantern;
}
}

