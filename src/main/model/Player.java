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
        return false; // STUB
    }

    // REQUIRES: amount >= 0
    // MODIFIES: this
    // EFFECTS: if inv.useFuel(amount) then lantern.relight(amount) and returns true; else returns false.
    public boolean refuelLantern(int amount) {
        return false; // STUB
    } 



}

