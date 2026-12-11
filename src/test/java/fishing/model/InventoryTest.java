package fishing.model;

import fishing.model.bait.BlueBait;
import fishing.model.bait.MegaBait;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryTest {
    @Test
    void sameBaitIsCountedTogether() {
        Inventory inventory = new Inventory();
        inventory.addBait(new BlueBait(), 2);
        inventory.addBait(new BlueBait(), 3);
        assertEquals(5, inventory.getCount(new BlueBait()));
        assertEquals(0, inventory.getCount(new MegaBait()));
    }

    @Test
    void removeTakesOne() {
        Inventory inventory = new Inventory();
        inventory.addBait(new MegaBait(), 2);
        assertTrue(inventory.removeBait(new MegaBait()));
        assertEquals(1, inventory.getCount(new MegaBait()));
    }

    @Test
    void cantRemoveWhenEmpty() {
        assertFalse(new Inventory().removeBait(new BlueBait()));
    }

    @Test
    void amountMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory().addBait(new BlueBait(), 0));
    }
}
