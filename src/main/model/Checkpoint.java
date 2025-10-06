package model;

import java.awt.Point;

// Represents a user-created checkpoint at a visited location // 

public final class Checkpoint {
    private final String name;
    private final Point position;
    private final long createdAtTick;


    // REQUIRES String-length name > 0 
    public Checkpoint (String name, Point position, long createdAtTick) {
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

    public long getCreatedAtTick () {
        return createdAtTick;
    }
}
