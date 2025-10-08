package model;

import static org.junit.jupiter.api.Assertions.fail;

import java.awt.Point;
import java.util.*;

// The cave model, with the small grid, player, torches, checkpoints, discovered tiles, and time.

public final class Cave {
    private final int width;
    private final int height;
    private final TileKind[][] tiles;
    private final Player player;
    private final List<LightSource> torches = new ArrayList<>();
    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final Set<Point> discovered = new HashSet<>();
    private long time = 0L;


// REQUIRES: rectangular tiles and non-null; play != null
// EFFECTS: constructs a cave, marks the player's start tile as discovered
public Cave(TileKind[][] tiles, Player player) {
    // stub
}

// MODIFIES: this
// EFFECTS: moves the player one tile if passable; marks discovered; returns true iff moved.
public boolean movePlaye(Direction d) {
    return false; // stub
}

// MODIFIES: this
// EFFECTS: if 'where' is passable and inventory has a torch, consumes one torch and adds a torch at 'where';
//          returns true if torch was placed
public boolean placeTorch(Point where) {
    if (!isPassable(where)) return false;
    // stub
}
  
// MODIFIES: this
// EFFECTS: advances world by one tick; ticks player's lantern and each torch; increments time.
public void tickAll() {
    // stub
}

// EFFECTS: returns set of visible tiles = union of tiles with total distance traveled along the grid
//          <= radius from each lit source (player lantern + torches). 
public Set<Point> visibleNow() {
    Set<Point> vis = new HashSet<>();
    // stub 
}

// REQUIRES: name != null && !name.isBlank()
// MODIFIES: this
// EFFECTS: if player's current tile is in discovered and no checkpoint with same (case-insensitive) name exists,
//          adds a checkpoint (createdAtTick=time) and returns true; else returns false and no change.
public boolean addCheckpoint(String name) {
    return false;
}

// EFFECTS: returns a new list of checkpoints sorted by createdAtTick ascending
public List<Checkpoint> listCheckpoints() {
    List<Checkpoint> out = new ArrayList<>(checkpoints);
    return out;
}

// MODIFIES: vis
// EFFECTS: adds all in-bounds floor tiles within radius of center
void addRadius(Set<Point> vis, Point center, int radius) {
    if (radius < 0 || center == null) return; // stub
}


private boolean containsPoint(Set<Point> set, Point target) {
    return false; //stub
}

public Player getPlayer() {
    return player;
}

public long getTime() {
    return time;
}

public Set<Point> getDiscovered() {
    return new HashSet<>(discovered);
}

public List<LightSource> getTorches() {
    return new ArrayList<>(torches);
}

}