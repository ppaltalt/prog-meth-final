package fishing.logic;

import fishing.TestFish;
import fishing.model.CastZone;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.NormalBait;
import fishing.model.bait.RareBait;
import fishing.model.bait.SuperBait;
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

    private final TestFish dayCommon = new TestFish("Day common", Rarity.COMMON, TimeOfDay.DAY);
    private final TestFish nightCommon = new TestFish("Night common", Rarity.COMMON, TimeOfDay.NIGHT);
    private final TestFish rare = new TestFish("Rare", Rarity.RARE);
    private final TestFish nightSuperRare = new TestFish("Night super rare", Rarity.SUPER_RARE, TimeOfDay.NIGHT);
    private final TestFish nightSsr = new TestFish("Night SSR", Rarity.SSR, TimeOfDay.NIGHT);
    private final FishCatalog catalog = new FishCatalog(List.of(dayCommon, nightCommon, rare, nightSuperRare, nightSsr));

    @Test
    void normalBaitOnlyAllowsCommonAndRare() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new NormalBait(), CastZone.OPEN_WATER, TimeOfDay.NIGHT);
        assertEquals(60.0 / 88, chances.get(Rarity.COMMON), EPSILON);
        assertEquals(28.0 / 88, chances.get(Rarity.RARE), EPSILON);
        assertFalse(chances.containsKey(Rarity.SUPER_RARE));
    }

    @Test
    void superBaitSkipsCommon() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new SuperBait(), CastZone.OPEN_WATER, TimeOfDay.NIGHT);
        assertFalse(chances.containsKey(Rarity.COMMON));
        assertEquals(0.70, chances.get(Rarity.RARE), EPSILON);
        assertEquals(0.25, chances.get(Rarity.SUPER_RARE), EPSILON);
        assertEquals(0.05, chances.get(Rarity.SSR), EPSILON);
    }

    @Test
    void deepCastRaisesSsrChance() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new SuperBait(), CastZone.DEEP, TimeOfDay.NIGHT);
        assertEquals(3.0 / 46, chances.get(Rarity.SSR), EPSILON);
    }

    @Test
    void rarityWithNoActiveFishIsSkipped() {
        Map<Rarity, Double> chances = new CatchPicker(catalog, new Random(1))
                .getRarityChances(new RareBait(), CastZone.OPEN_WATER, TimeOfDay.DAY);
        assertFalse(chances.containsKey(Rarity.SUPER_RARE));
        double total = chances.values().stream().mapToDouble(Double::doubleValue).sum();
        assertEquals(1.0, total, EPSILON);
    }

    @Test
    void pickedFishAreAlwaysActiveAndAllowed() {
        CatchPicker picker = new CatchPicker(catalog, new Random(2));
        for (int i = 0; i < 2000; i++) {
            Fish fish = picker.pickFish(new NormalBait(), CastZone.OPEN_WATER, TimeOfDay.DAY);
            assertNotNull(fish);
            assertTrue(fish.isActiveAt(TimeOfDay.DAY), fish.getName());
            assertTrue(new NormalBait().canAttract(fish), fish.getName());
        }
    }

    @Test
    void picksFollowTheChances() {
        CatchPicker picker = new CatchPicker(catalog, new Random(3));
        int ssr = 0;
        int picks = 20000;
        for (int i = 0; i < picks; i++) {
            if (picker.pickFish(new SuperBait(), CastZone.OPEN_WATER, TimeOfDay.NIGHT).getRarity() == Rarity.SSR) {
                ssr++;
            }
        }
        assertEquals(0.05, (double) ssr / picks, 0.01);
    }

    @Test
    void nothingBitesWhenNoFishMatches() {
        FishCatalog nightOnly = new FishCatalog(List.of(nightCommon));
        CatchPicker picker = new CatchPicker(nightOnly, new Random(4));
        assertNull(picker.pickFish(new NormalBait(), CastZone.OPEN_WATER, TimeOfDay.DAY));
        assertTrue(picker.getRarityChances(new NormalBait(), CastZone.OPEN_WATER, TimeOfDay.DAY).isEmpty());
    }

    @Test
    void candidatesAreFilteredByRarityTimeAndBait() {
        CatchPicker picker = new CatchPicker(catalog, new Random(5));
        assertEquals(List.of(nightCommon), picker.getCandidates(new NormalBait(), TimeOfDay.NIGHT, Rarity.COMMON));
        assertTrue(picker.getCandidates(new NormalBait(), TimeOfDay.NIGHT, Rarity.SSR).isEmpty());
    }
}
