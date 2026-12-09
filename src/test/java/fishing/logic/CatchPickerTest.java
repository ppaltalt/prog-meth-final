package fishing.logic;

import fishing.TestFish;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.BlueBait;
import fishing.model.bait.GoldWormBait;
import fishing.model.bait.MegaBait;
import fishing.model.bait.NormalBait;
import fishing.model.bait.WormBait;
import fishing.model.fish.Fish;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatchPickerTest {

    private static final double EPSILON = 1e-9;

    private final TestFish common = new TestFish("Common", Rarity.COMMON);
    private final TestFish rare = new TestFish("Rare", Rarity.RARE);
    private final TestFish superRare = new TestFish("SR", Rarity.SUPER_RARE);
    private final TestFish ssr = new TestFish("SSR", Rarity.SSR);
    private final FishCatalog catalog = new FishCatalog(List.of(common, rare, superRare, ssr));

    @Test
    void normalBaitUsesItsOwnRarityTable() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new NormalBait(), TimeOfDay.NIGHT);
        assertEquals(0.66, chances.get(Rarity.COMMON), EPSILON);
        assertEquals(0.33, chances.get(Rarity.RARE), EPSILON);
        assertEquals(0.01, chances.get(Rarity.SUPER_RARE), EPSILON);
        assertFalse(chances.containsKey(Rarity.SSR));
    }

    @Test
    void blueBaitOnlyCatchesRare() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new BlueBait(), TimeOfDay.DAY);
        assertEquals(1, chances.size());
        assertEquals(1.0, chances.get(Rarity.RARE), EPSILON);
    }

    @Test
    void megaBaitOnlyCatchesSr() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new MegaBait(), TimeOfDay.AFTERNOON);
        assertEquals(1, chances.size());
        assertEquals(1.0, chances.get(Rarity.SUPER_RARE), EPSILON);
    }

    @Test
    void wormBaitUsesItsEightyTwentyTable() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new WormBait(), TimeOfDay.NIGHT);
        assertEquals(0.8, chances.get(Rarity.RARE), EPSILON);
        assertEquals(0.2, chances.get(Rarity.SUPER_RARE), EPSILON);
    }

    @Test
    void goldWormBaitUsesItsSixtyThirtyTenTable() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new GoldWormBait(), TimeOfDay.NIGHT);
        assertEquals(0.6, chances.get(Rarity.RARE), EPSILON);
        assertEquals(0.3, chances.get(Rarity.SUPER_RARE), EPSILON);
        assertEquals(0.1, chances.get(Rarity.SSR), EPSILON);
    }

    @Test
    void rarityWithNoActiveFishIsSkippedAndTheRestIsRescaled() {
        TestFish dayCommon = new TestFish("Day common", Rarity.COMMON, TimeOfDay.DAY);
        TestFish nightRare = new TestFish("Night rare", Rarity.RARE, TimeOfDay.NIGHT);
        FishCatalog dayOnly = new FishCatalog(List.of(dayCommon, nightRare));
        Map<Rarity, Double> chances = new CatchPicker(dayOnly, new Random(1))
                .getRarityChances(new NormalBait(), TimeOfDay.DAY);
        assertEquals(1.0, chances.get(Rarity.COMMON), EPSILON);
        assertFalse(chances.containsKey(Rarity.RARE));
        double total = chances.values().stream().mapToDouble(Double::doubleValue).sum();
        assertEquals(1.0, total, EPSILON);
    }

    @Test
    void pickedFishAreAlwaysActiveAndAllowed() {
        TestFish dayCommon = new TestFish("Day common", Rarity.COMMON, TimeOfDay.DAY);
        TestFish nightCommon = new TestFish("Night common", Rarity.COMMON, TimeOfDay.NIGHT);
        FishCatalog dayCatalog = new FishCatalog(List.of(dayCommon, nightCommon));
        CatchPicker picker = new CatchPicker(dayCatalog, new Random(2));
        for (int i = 0; i < 2000; i++) {
            Fish fish = picker.pickFish(new NormalBait(), TimeOfDay.DAY);
            assertNotNull(fish);
            assertTrue(fish.isActiveAt(TimeOfDay.DAY), fish.getName());
            assertTrue(new NormalBait().canAttract(fish), fish.getName());
        }
    }

    @Test
    void picksFollowTheChances() {
        CatchPicker picker = new CatchPicker(catalog, new Random(3));
        int ssrPicks = 0;
        int picks = 20000;
        for (int i = 0; i < picks; i++) {
            if (picker.pickFish(new GoldWormBait(), TimeOfDay.NIGHT).getRarity() == Rarity.SSR) {
                ssrPicks++;
            }
        }
        assertEquals(0.10, (double) ssrPicks / picks, 0.01);
    }

    @Test
    void nothingBitesWhenNoFishMatches() {
        TestFish nightOnly = new TestFish("Night only", Rarity.COMMON, TimeOfDay.NIGHT);
        FishCatalog nightCatalog = new FishCatalog(List.of(nightOnly));
        CatchPicker picker = new CatchPicker(nightCatalog, new Random(4));
        assertNull(picker.pickFish(new NormalBait(), TimeOfDay.DAY));
        assertTrue(picker.getRarityChances(new NormalBait(), TimeOfDay.DAY).isEmpty());
    }

    @Test
    void candidatesAreFilteredByRarityTimeAndBait() {
        TestFish dayCommon = new TestFish("Day common", Rarity.COMMON, TimeOfDay.DAY);
        TestFish nightCommon = new TestFish("Night common", Rarity.COMMON, TimeOfDay.NIGHT);
        FishCatalog mixed = new FishCatalog(List.of(dayCommon, nightCommon, ssr));
        CatchPicker picker = new CatchPicker(mixed, new Random(5));
        assertEquals(List.of(nightCommon), picker.getCandidates(new NormalBait(), TimeOfDay.NIGHT, Rarity.COMMON));
        assertTrue(picker.getCandidates(new NormalBait(), TimeOfDay.NIGHT, Rarity.SSR).isEmpty());
    }
}
