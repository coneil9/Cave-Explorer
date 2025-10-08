package model;

import org.junit.jupiter.api.Test;

import static org.junit.Assert.assertEquals;

import java.awt.Point;
import org.junit.jupiter.api.Assertions;

class CaveCheckpointTest {
    @Test
    void testConstructor(){
        Point p = new Point(2,3);
        Checkpoint c = new Checkpoint("Base", p, 5L);

        assertEquals("Base", c.getName());
        assertEquals(2, c.getPosition().x);
        assertEquals(3, c.getPosition().y);
        assertEquals(5L, c.getCreatedAtTick());

    }
}
