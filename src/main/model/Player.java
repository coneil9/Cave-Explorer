package model;

import java.awt.Point;
import persistence.Writable;
import org.json.JSONObject;

import model.EventLog;
import model.Event;

// The player: position, lantern on player, and inventory

public class Player implements Writable {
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
    public boolean move(Direction d, Cave cave) {
        Point p = new Point(pos);
       // use switch because it executes different blocks of code based on the value of a 
       // single expression. //  (more readable then if-else if statements)
        // break ensures that the program exits the switch statement,
        // preventing the rest of them to be executed.   
        switch (d) {    
            case NORTH: p.translate(0, -1);             
            break;                                                                                               
            case SOUTH: p.translate(0, 1);         
            break;
            case EAST: p.translate(1, 0);
            break;
            case WEST: p.translate(-1, 0);
            break;
            default:
                break;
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
        if (amount < 0) {
            return false;
        }
        if (inv.useFuel(amount)) {
            lantern.relight(amount);
            EventLog.getInstance().logEvent(new Event("Lantern refueled by " + amount
                    + " (intensity=" + lantern.getIntensity() + ")"));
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

    // EFFECTS: returns JSON: { pos:{x,y}, lantern:{max,intensity,decay,lit} } //
    @Override
    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        o.put("pos", pointToJson(pos));
        JSONObject l = new JSONObject();
        l.put("max", lantern.getMaxIntensity());
        l.put("intensity", lantern.getIntensity());
        l.put("decay", lantern.getDecayPerTick());
        l.put("lit", lantern.isLit());
        o.put("lantern", l);
        return o;
    }

    // EFFECTS: helper to encode a Point //
    private static JSONObject pointToJson(Point p) {
        JSONObject j = new JSONObject();
        j.put("x", p.x);
        j.put("y", p.y);
        return j;
    }
}

