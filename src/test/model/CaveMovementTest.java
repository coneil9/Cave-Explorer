package model;

import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

class CaveMovementTest {
    private TileKind floor() { 
        return TileKind.FLOOR; 
    }

    private TileKind wall() { 
        return TileKind.WALL; 
    }

    @Test
    void testMoveAndDiscover() {
        TileKind[][] tiles = {
            {wall(),wall(),wall()},
            {wall(),floor(),floor()},
            {wall(),wall(),wall()}
        };
        Inventory inv = new Inventory();
        LightSource lantern = new LightSource(true, null, 80, 30, 0, true);
        Player player = new Player(new Point(1,1), lantern, inv);
        Cave cave = new Cave(tiles, player);

        assertTrue(cave.movePlayer(Direction.EAST));      // move to (2,1)
        assertEquals(2, cave.getDiscovered().size());  // (1,1) and (2,1)
        assertFalse(cave.movePlayer(Direction.SOUTH));     // wall
        assertEquals(2, cave.getDiscovered().size());
    }

    @Test 
    void testAddedToCatchBug() {
        TileKind[][] tiles = {
            {wall(),wall(),wall()},
            {wall(),floor(),floor()},
            {wall(),wall(),wall()}
        };
        Inventory inv = new Inventory();
        LightSource lantern = new LightSource(true, null, 80, 30, 0, true);
        Player player = new Player(new Point(1,1), lantern, inv);
        Cave cave = new Cave(tiles, player);

   
        assertTrue(cave.getDiscovered().contains(new Point(1,1)));
        assertTrue(cave.movePlayer(Direction.EAST));
        assertTrue(cave.getDiscovered().contains(new Point(2, 1)));
        assertEquals(2, cave.getDiscovered().size());


        
    }

}
