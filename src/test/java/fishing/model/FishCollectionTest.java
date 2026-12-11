package fishing.model;

import fishing.TestFish;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishCollectionTest {
    private TestFish carp = new TestFish("Carp", Rarity.COMMON);
    private TestFish pike = new TestFish("Pike", Rarity.SUPER_RARE);

    @Test
    void firstCatchIsNew() {
        FishCollection collection = new FishCollection();
        assertTrue(collection.addCatch(carp));
        assertFalse(collection.addCatch(carp));
        assertEquals(2, collection.getCatchCount(carp));
        assertEquals(1, collection.getSpeciesCaught());
    }

    @Test
    void hasCaughtOnlyAfterCatching() {
        FishCollection collection = new FishCollection();
        assertFalse(collection.hasCaught(pike));
        assertEquals(0, collection.getCatchCount(pike));
        collection.addCatch(pike);
        assertTrue(collection.hasCaught(pike));
    }
}
