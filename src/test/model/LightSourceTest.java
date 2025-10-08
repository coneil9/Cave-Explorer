package model;

import static org.junit.jupiter.api.Assertions.*;
import java.awt.Point;
import org.junit.jupiter.api.Test;

class LightSourceTest {
    @Test
    void testTickExtinguishesAtZero() {
        LightSource t = new LightSource(false, new Point(1,1), 20, 1, 5 ,true);
        t.tick();
        assertEquals(0, t.getIntensity());
        assertFalse(t.isLit());
    }

    @Test
    void testRelight() {
        LightSource l = new LightSource(true, null, 50, 45, 1, true);
        l.relight(10);
        assertEquals(50, l.getIntensity());
        assertTrue(l.isLit());
    }

    @Test
    void testEffectiveRadius() {
        LightSource l = new LightSource(true, null, 100, 37, 0, true);
        assertEquals(3, l.effectiveRadius()); // 37/10 = 3
        l.relight(3); // makes it 40 -> 40/10 = 4
        assertEquals(4, l.effectiveRadius());
    }
}
