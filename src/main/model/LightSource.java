package model;

import java.awt.Point;

// A light source with intensity that can decay each tick.
// For the lantern the position can be null because it is attached to the player position
// For the torches the position is the tile where it is placed.

public final class LightSource {
    private final boolean isLantern;
    private final Point position;
    private final int maxIntensity;
    private int intensity; 
    private int decayPerTick;
    private boolean lit;
    
    // REQUIRES: maxIntensity > 0; intensity in [0, maxIntensity]; decayPerTick >= 0
    // EFFECTS: constructs a light source; copies position if not null
    public LightSource(boolean isLantern, Point position, int maxIntensity, 
                    int intensity, int decayPerTick, boolean lit) {
        this.isLantern = isLantern;
        this.position = (position == null) ? null : new Point(position);
        this.maxIntensity = maxIntensity;
        this.intensity = Math.max(0, Math.min(maxIntensity, intensity));
        this.decayPerTick = Math.max(0, decayPerTick);
    }

    // EFFECTS: returns non-negative radius from the current light intensity
    public int effectiveRadius() {
        return Math.max(0, intensity / 10);
    }

    // MODIFIES: this
    // EFFECTS: intensity = max(0, intensity - decayPerTick); will set lit=false
    // if intensity== 0
    public void tick() {
        intensity = Math.max(0, intensity - decayPerTick);
        if (intensity == 0) {
            lit = false;
        }
    }

    // REQUIRES: amount >= 0
    // MODIFIES: this
    // EFFECTS: intensity = min(maxIntensity, intensity + amount); sets lit=true if intensity>0
    public void relight(int amount) {
        if (amount < 0) {
            return;
        }
        intensity = Math.min(maxIntensity, intensity + amount);
        if (intensity > 0) {
            lit = true;
        }
    }

    // MODIFIES: this
    // EFFECTS: sets decay to max(0, newRate)
    public void setDecayTick(int newRate) {
        decayPerTick = Math.max(0, newRate);
    }

    public boolean isLantern() {
        return isLantern;
    }

    public Point getPosition() {
        return position == null ? null : new Point(position);
    }

    public int getMaxIntensity() {
        return maxIntensity;
    }

    public int getIntensity() { 
        return intensity;
    }

    public int getDecayPerTick() {
        return decayPerTick;
    }

    public boolean isLit() {
        return lit; 
    }
}
