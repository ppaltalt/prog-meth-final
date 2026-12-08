package fishing.model;

import fishing.model.bait.RareBait;
import fishing.model.bait.SuperBait;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryTest {

    @Test
    void baitOfTheSameKindIsCountedTogether() {
        Inventory inventory = new Inventory();
        inventory.add(new RareBait(), 2);
        inventory.add(new RareBait(), 3);
        assertEquals(5, inventory.getCount(new RareBait()));
        assertEquals(0, inventory.getCount(new SuperBait()));
    }

    @Test
    void removeTakesOneAndDropsEmptyEntries() {
        Inventory inventory = new Inventory();
        inventory.add(new SuperBait(), 1);
        assertTrue(inventory.remove(new SuperBait()));
        assertEquals(0, inventory.getCount(new SuperBait()));
        assertTrue(inventory.getAllBait().isEmpty());
    }

    @Test
    void removeReturnsFalseWhenThereIsNone() {
        assertFalse(new Inventory().remove(new RareBait()));
    }

    @Test
    void quantityMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory().add(new RareBait(), 0));
    }
}
