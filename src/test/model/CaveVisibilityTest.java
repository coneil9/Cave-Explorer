package model;

import org.junit.jupiter.api.Test;
import java.awt.Point;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CaveVisibilityTest {
    private TileKind F() { return TileKind.FLOOR; }
    private TileKind W() { return TileKind.WALL; }

    @Test
    void testVisibleNowUsesRadiusNoOcclusion() {
        TileKind[][] tiles = {
            {W(),W(),W(),W(),W()},
            {W(),F(),F(),F(),W()},
            {W(),F(),F(),F(),W()},
            {W(),F(),F(),F(),W()},
            {W(),W(),W(),W(),W()}
        };
        Inventory inv = new Inventory();
        LightSource lantern = new LightSource(true, null, 80, 30, 0, true); // radius = 3
        Player player = new Player(new Point(2,2), lantern, inv);
        Cave cave = new Cave(tiles, player);

        Set<Point> vis = cave.visibleNow();
        assertTrue(vis.contains(new Point(2,2))); // center
        assertTrue(vis.contains(new Point(2,1))); // within radius
        assertFalse(vis.contains(new Point(0,0))); // wall & out of bounds of FLOOR anyway
    }
}
