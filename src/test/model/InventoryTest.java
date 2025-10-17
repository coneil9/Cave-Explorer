package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {
    @Test
    void addAndUseFuel() {
        Inventory inv = new Inventory();
        inv.addFuel(10);
        assertEquals(10, inv.getFuelUnits());

        assertTrue(inv.useFuel(7));
        assertEquals(3, inv.getFuelUnits());

        assertFalse(inv.useFuel(5));
        assertEquals(3, inv.getFuelUnits());
    }
    
    @Test
    void addAndUseTorch() {
        Inventory inv = new Inventory();
        inv.addTorch(2);
        assertEquals(2, inv.getTorchCount());
        
        assertTrue(inv.useTorch());
        assertEquals(1, inv.getTorchCount());

        assertTrue(inv.useTorch());
        assertEquals(0, inv.getTorchCount());

        assertFalse(inv.useTorch());
        assertEquals(0, inv.getTorchCount());
    }
}
