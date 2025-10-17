package model;

import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

class CaveTorchTest {
    private TileKind floor() { 
        return TileKind.FLOOR; 
    }

    private TileKind wall() { 
        return TileKind.WALL; 
    }

    @Test
    void testPlaceTorchRequiresTorchAndFloor() {
        TileKind[][] tiles = {
            {wall(),wall(),wall()},
            {wall(),floor(),wall()},
            {wall(),wall(),wall()}
        };
        Inventory inv = new Inventory();
        inv.addTorch(1);
        LightSource lantern = new LightSource(true, null, 80, 50, 1, true);
        Player player = new Player(new Point(1,1), lantern, inv);
        Cave cave = new Cave(tiles, player);

        assertTrue(cave.placeTorch(new Point(1,1)));
        assertEquals(0, inv.getTorchCount());
        assertFalse(cave.placeTorch(new Point(0,0))); // wall
    }

    @Test
    void testTickDecaysTorches() {
        TileKind[][] tiles = {
            {wall(),wall(),wall()},
            {wall(),floor(),wall()},
            {wall(),wall(),wall()}
        };
        Inventory inv = new Inventory();
        inv.addTorch(1);
        LightSource lantern = new LightSource(true, null, 80, 50, 0, true); // lantern no decay to isolate
        Player player = new Player(new Point(1,1), lantern, inv);
        Cave cave = new Cave(tiles, player);

        assertTrue(cave.placeTorch(new Point(1,1)));
        int before = cave.getTorches().get(0).getIntensity();
        cave.tickAll();
        int after = cave.getTorches().get(0).getIntensity();
        assertTrue(after < before);
        assertEquals(1L, cave.getTime());
    }
}
