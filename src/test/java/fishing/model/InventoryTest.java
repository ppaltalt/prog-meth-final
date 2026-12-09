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
    void baitOfTheSameKindIsCountedTogether() {
        Inventory inventory = new Inventory();
        inventory.add(new BlueBait(), 2);
        inventory.add(new BlueBait(), 3);
        assertEquals(5, inventory.getCount(new BlueBait()));
        assertEquals(0, inventory.getCount(new MegaBait()));
    }

    @Test
    void removeTakesOneAndDropsEmptyEntries() {
        Inventory inventory = new Inventory();
        inventory.add(new MegaBait(), 1);
        assertTrue(inventory.remove(new MegaBait()));
        assertEquals(0, inventory.getCount(new MegaBait()));
        assertTrue(inventory.getAllBait().isEmpty());
    }

    @Test
    void removeReturnsFalseWhenThereIsNone() {
        assertFalse(new Inventory().remove(new BlueBait()));
    }

    @Test
    void quantityMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory().add(new BlueBait(), 0));
    }
}
