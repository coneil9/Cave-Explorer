package model;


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
        this.height = tiles.length;
        this.width = tiles[0].length;
        this.tiles = tiles;
        this.player = player;
        discovered.add(new Point(player.getPos()));
    }
    
    // EFFECTS: returns true iff p in bounds and tiles[p] == FLOOR. //
    public boolean isPassable(Point p) {
        if (p.x < 0 || p.y < 0 || p.x >= width || p.y >= height) {
            return false;
        }
        return tiles[p.y][p.x] == TileKind.FLOOR;
    }
    
    
    // MODIFIES: this
    // EFFECTS: moves the player one tile if passable; marks discovered; returns true if moved.
    public boolean movePlayer(Direction d) {
        boolean moved = player.move(d, this);
        if (moved) {
            discovered.add(new Point(player.getPos()));
        }
        return moved;
    }
    
    // MODIFIES: this
    // EFFECTS: if 'where' is passable and inventory has a torch, consumes one torch and adds a torch at 'where';
    //          returns true if torch was placed
    public boolean placeTorch(Point where) {
        if (!isPassable(where)) {
            return false;
        }
        if (!player.getInventory().useTorch()) {
            return false;
        }
        LightSource t = new LightSource(false, where, 60, 60, 1, true);
        torches.add(t);
        return true;
    }
      
    // MODIFIES: this
    // EFFECTS: advances world by one tick; ticks player's lantern and each torch; increments time.
    public void tickAll() {
        player.getLantern().tick();
        for (LightSource t : torches) {
            t.tick();
        }
        time++;
    }
    
    
    // EFFECTS: returns set of visible tiles = union of tiles with total distance traveled along the grid
    //          <= radius from each lit source (player lantern + torches). 
    public Set<Point> visibleNow() {
        Set<Point> vis = new HashSet<>();
        addRadius(vis, player.getPos(), player.getLantern().effectiveRadius());
        for (LightSource t : torches) {
            if (t.isLit()) { 
                addRadius(vis, t.getPosition(), t.effectiveRadius());
            }
        }
        return vis;
    }
    
    // REQUIRES: name != null && !name.isBlank()
    // MODIFIES: this
    // EFFECTS: if player's current tile is in discovered and no checkpoint with same (case-insensitive) name exists,
    //          adds a checkpoint (createdAtTick=time) and returns true; else returns false and no change.
    public boolean addCheckpoint(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        Point here = player.getPos();
        if (!discovered.contains(here)) {
            return false;
        } 
        for (Checkpoint c : checkpoints) {
            if (c.getName().equalsIgnoreCase(name)) {
                return false;
            }
        }
        checkpoints.add(new Checkpoint(name, here, time));
        return true;
    }
    
    // EFFECTS: returns a new list of checkpoints sorted by createdAtTick ascending
    public List<Checkpoint> listCheckpoints() {
        List<Checkpoint> out = new ArrayList<>(checkpoints);
        out.sort(Comparator.comparingLong(Checkpoint::getCreatedAtTick));
        return out;
    }
    
    // MODIFIES: vis
    // EFFECTS: is given a tile, and a non-negative radius,
    // and adds all in-bounds floor tiles within radius of center
    // into the set of visible tiles as long as the tile is in the
    // bounds and is a tileKind of floor.
    void addRadius(Set<Point> vis, Point center, int radius) {
        if (radius < 0 || center == null) { 
            return;
        }
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int x = center.x + dx;
                int y = center.y + dy;
                if (x >= 0 && y >= 0 && x < width && y < height && tiles[y][x] == TileKind.FLOOR) {
                    vis.add(new Point(x,y));
                }
            }
        }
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