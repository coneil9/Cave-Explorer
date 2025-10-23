package model;

import java.awt.Point;
/**
 * Bridge for persistence to reconstruct a Cave exactly.
 * Exposes public static methods that forward to package-private
 * "raw" mutators inside Cave.
 */

public final class CaveLoadSupport {

    private CaveLoadSupport() { 
    }

    public static void addTorchRaw(Cave cave, LightSource torch) {
        cave.addTorchRaw(torch);
    }

    public static void addCheckpointRaw(Cave cave, Checkpoint cp) {
        cave.addCheckpointRaw(cp);
    }

    public static void addDiscoveredRaw(Cave cave, Point p) {
        cave.addDiscoveredRaw(p);
    }

    public static void setTimeRaw(Cave cave, long t) {
        cave.setTimeRaw(t);
    }
}
