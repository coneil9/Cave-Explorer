package model;

import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

class PlayerInventoryTest {
    @Test
    void testRefuelConsumesFuelAndBoostsLantern() {
        Inventory inv = new Inventory();
        inv.addFuel(10);
        LightSource lantern = new LightSource(true, null, 80, 40, 1, true);
        Player p = new Player(new Point(0,0), lantern, inv);

        assertTrue(p.refuelLantern(5));
        assertEquals(5, inv.getFuelUnits());
        assertEquals(45, lantern.getIntensity());

        assertFalse(p.refuelLantern(10));
        assertEquals(5, inv.getFuelUnits());
        assertEquals(45, lantern.getIntensity());
        
    }
}