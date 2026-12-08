package fishing.model;

import fishing.TestFish;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishCollectionTest {

    private final TestFish carp = new TestFish("Carp", Rarity.COMMON);
    private final TestFish pike = new TestFish("Pike", Rarity.SUPER_RARE);

    @Test
    void firstCatchOfASpeciesIsNew() {
        FishCollection collection = new FishCollection();
        assertTrue(collection.record(carp));
        assertFalse(collection.record(carp));
        assertEquals(2, collection.getCatchCount(carp));
        assertEquals(1, collection.getSpeciesCaught());
    }

    @Test
    void completeWhenEverySpeciesIsCaught() {
        FishCollection collection = new FishCollection();
        collection.record(carp);
        assertFalse(collection.isComplete(2));
        collection.record(pike);
        assertTrue(collection.isComplete(2));
        assertTrue(collection.hasCaught(pike));
    }
}
