package model;

import java.awt.Point;
import org.json.JSONObject;
import persistence.Writable;

// Represents a user-created checkpoint at a visited location // 

public final class Checkpoint implements Writable {
    private final String name;
    private final Point position;
    private final long createdAtTick;


    // REQUIRES: name != null && !name.isBlank(); position !=null; createdAtTick >= 0
    // MODIFIES: this
    // EFFECTS: Assigns a name and creates a new checkpoint at the given name, position,
    //          and creation tick.
    public Checkpoint(String name, Point position, long createdAtTick) {
        this.name = name;
        this.position = new Point(position);
        this.createdAtTick = createdAtTick;
    }

    public String getName() {
        return name;
    }

    public Point getPosition() {
        return position;
    }

    public long getCreatedAtTick() {
        return createdAtTick;
    }

    /** EFFECTS: returns JSON: { name, pos:{x,y}, tick } */
    @Override
    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        o.put("name", name);
        o.put("pos", pointToJson(position));
        o.put("tick", createdAtTick);
        return o;
    }

    /** EFFECTS: helper to encode a Point */
    private static JSONObject pointToJson(Point p) {
        JSONObject j = new JSONObject();
        j.put("x", p.x);
        j.put("y", p.y);
        return j;
    }
}
