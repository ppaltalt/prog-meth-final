package fishing.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RarityTest {
    @Test
    void basePointsMatchTheReadme() {
        assertEquals(10, Rarity.COMMON.getBasePoints());
        assertEquals(50, Rarity.RARE.getBasePoints());
        assertEquals(100, Rarity.SUPER_RARE.getBasePoints());
        assertEquals(1000, Rarity.SSR.getBasePoints());
    }

    @Test
    void rarerFishAreNeverSlower() {
        Rarity[] all = Rarity.values();
        for (int i = 1; i < all.length; i++) {
            assertTrue(all[i].getSpeed() >= all[i - 1].getSpeed());
        }
    }

    @Test
    void numbersAreInRange() {
        for (Rarity rarity : Rarity.values()) {
            assertTrue(rarity.getHookWindow() > 0);
            assertTrue(rarity.getBarSize() > 0 && rarity.getBarSize() < 1);
            assertTrue(rarity.getFillRate() > 0);
        }
    }
}
