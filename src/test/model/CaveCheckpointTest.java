package model;

import org.junit.jupiter.api.Test;
import java.awt.Point;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CaveCheckpointTest {
    private TileKind F() { return TileKind.FLOOR; }
    private TileKind W() { return TileKind.WALL; }

    @Test
    void addCheckpointRequiresDiscoveredUniqueName() {
        TileKind[][] tiles = {
            {W(),W(),W()},
            {W(),F(),W()},
            {W(),W(),W()}
        };
        Inventory inv = new Inventory();
        LightSource lantern = new LightSource(true, null, 80, 50, 0, true);
        Player player = new Player(new Point(1,1), lantern, inv);
        Cave cave = new Cave(tiles, player);

        assertTrue(cave.addCheckpoint("Base"));
        assertFalse(cave.addCheckpoint("Base")); // duplicate (case-insensitive)
        assertTrue(cave.addCheckpoint("Alpha"));
        List<Checkpoint> list = cave.listCheckpoints();
        assertEquals(2, list.size());
        assertEquals("Base", list.get(0).getName());
    }
}
