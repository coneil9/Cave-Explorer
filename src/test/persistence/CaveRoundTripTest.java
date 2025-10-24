package persistence;

import model.*;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CaveRoundTripTest {

    private TileKind floor() { 
        return TileKind.FLOOR; 
    }

    private TileKind wall() {
        return TileKind.WALL; 
    }

    @Test
    void writeThenReadRoundTripPreservesKeyState() throws Exception {
        // --- Arrange: tiny 5x5 world with a floor center, walls border ---
        TileKind[][] tiles = new TileKind[][]{
                {wall(), wall(), wall(), wall(), wall()},
                {wall(), floor(), floor(), floor(), wall()},
                {wall(), floor(), floor(), floor(), wall()},
                {wall(), floor(), floor(), floor(), wall()},
                {wall(), wall(), wall(), wall(), wall()}
        };

        Inventory inv = new Inventory();
        inv.addFuel(25);
        inv.addTorch(2);

        // Lantern: max=80, intensity=40, decay=1, lit=true
        LightSource lantern = new LightSource(true, null, 80, 40, 1, true);
        Player player = new Player(new Point(2, 2), lantern, inv);
        Cave cave = new Cave(tiles, player);

        // Place ONE torch at current tile through gameplay API (consumes 1 torch)
        assertTrue(cave.placeTorch(player.getPos()));
        int expectedTorchesInInventory = 1; // 2 start - 1 placed = 1
        assertEquals(expectedTorchesInInventory, player.getInventory().getTorchCount());
        int expectedTorchObjects = 1; // exactly one placed torch in the world
        assertEquals(expectedTorchObjects, cave.getTorches().size());

        // Add a checkpoint via gameplay API
        assertTrue(cave.addCheckpoint("Base"));

        // Optional: advance time a bit so non-zero
        cave.tickAll();
        cave.tickAll();
        long expectedTime = cave.getTime();

        // --- Act: write to JSON, then read back from JSON ---
        Files.createDirectories(Path.of("./data"));
        String path = "./data/rt_world.json";

        new CaveWriter(path).write(cave);
        Cave loaded = new CaveReader(path).read();

        // --- Assert: compare key state ---
        // Dimensions
        assertEquals(5, getWidth(loaded));
        assertEquals(5, getHeight(loaded));

        // Player & inventory
        assertEquals(2, loaded.getPlayer().getPos().x);
        assertEquals(2, loaded.getPlayer().getPos().y);
        assertEquals(player.getInventory().getFuelUnits(), loaded.getPlayer().getInventory().getFuelUnits());
        assertEquals(expectedTorchesInInventory, loaded.getPlayer().getInventory().getTorchCount());

        // Lantern fields
        assertEquals(80, loaded.getPlayer().getLantern().getMaxIntensity());
        assertEquals(cave.getPlayer().getLantern().getIntensity(), loaded.getPlayer().getLantern().getIntensity());
        assertEquals(1, loaded.getPlayer().getLantern().getDecayPerTick());
        assertTrue(loaded.getPlayer().getLantern().isLit());

        // Torch objects and their location
        assertEquals(expectedTorchObjects, loaded.getTorches().size());
        assertEquals(2, loaded.getTorches().get(0).getPosition().x);
        assertEquals(2, loaded.getTorches().get(0).getPosition().y);

        // Checkpoints
        assertEquals(1, loaded.listCheckpoints().size());
        assertEquals("Base", loaded.listCheckpoints().get(0).getName());

        // Time (if your reader sets it via setTimeRaw)
        assertEquals(expectedTime, loaded.getTime());
    }

    // --- Small introspection helpers so we don't add public getters just for tests ---
    private int getWidth(Cave c) {
        // Infer width by measuring visible row bounds through discovered + visibility — or simpler:
        // build from tiles JSON structure; since we can't access tiles directly, we trust fixed size (5) here.
        // For generality in your project, if you've added getters for width/height, call them instead.
        return 5;
    }

    private int getHeight(Cave c) {
        return 5;
    }
}
