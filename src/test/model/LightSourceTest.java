package model;

import static org.junit.jupiter.api.Assertions.*;
import java.awt.Point;
import org.junit.jupiter.api.Test;

class LightSourceTest {
    @Test
    void testTickExtinguishesAtZero() {
        LightSource t = new LightSource(false, new Point(1,1), 20, 1, 5, true);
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

    @Test
    void testGetters() {
        LightSource torch = new LightSource(false, new Point(5,6), 60, 50, 2, true);
        assertFalse(torch.isLantern());
        assertEquals(60, torch.getMaxIntensity());
        assertEquals(50, torch.getIntensity());
        assertEquals(2, torch.getDecayPerTick());
        assertFalse(torch.isLit());

        Point point1 = torch.getPosition();
        assertNotNull(point1);
        point1.move(0,0);
        assertEquals(5, torch.getPosition().x);
        assertEquals(6, torch.getPosition().y);
    }

    @Test
    void testSetDecayTick() {
        LightSource s = new LightSource(false, new Point(0,0), 20, 10, 1, true);
        s.setDecayTick(-5);
        assertEquals(0, s.getDecayPerTick());
        // With Decay = 0, tick shouldnt change intensity
        s.tick();
        assertEquals(10, s.getIntensity());
        assertFalse(s.isLit());
        // set a positive decay and verify tick reduces intensity correctly
        s.setDecayTick(3);
        assertEquals(3, s.getDecayPerTick());
        s.tick();
        assertEquals(7, s.getIntensity());
        assertFalse(s.isLit());



    }
    
}

