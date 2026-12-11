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

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatchPickerTest {
    private static final double DELTA = 0.000001;

    private CatchPicker makePicker(int seed) {
        ArrayList<Fish> fish = new ArrayList<>();
        for (TimeOfDay time : TimeOfDay.values()) {
            for (Rarity rarity : Rarity.values()) {
                fish.add(new TestFish(rarity.getDisplayName() + " " + time.getDisplayName(), rarity, time));
            }
        }
        return new CatchPicker(new FishCatalog(fish), new Random(seed));
    }

    @Test
    void chancesFollowTheBaitTable() {
        CatchPicker picker = makePicker(1);
        assertEquals(0.66, picker.getChance(Rarity.COMMON, new NormalBait(), TimeOfDay.DAY), DELTA);
        assertEquals(0.33, picker.getChance(Rarity.RARE, new NormalBait(), TimeOfDay.DAY), DELTA);
        assertEquals(0.01, picker.getChance(Rarity.SUPER_RARE, new NormalBait(), TimeOfDay.DAY), DELTA);
        assertEquals(0.1, picker.getChance(Rarity.SSR, new GoldWormBait(), TimeOfDay.NIGHT), DELTA);
    }

    @Test
    void missingRaritiesAreSkipped() {
        ArrayList<Fish> fish = new ArrayList<>();
        fish.add(new TestFish("R", Rarity.RARE, TimeOfDay.DAY));
        fish.add(new TestFish("SR", Rarity.SUPER_RARE, TimeOfDay.DAY));
        CatchPicker picker = new CatchPicker(new FishCatalog(fish), new Random(2));
        assertEquals(0.0, picker.getChance(Rarity.SSR, new GoldWormBait(), TimeOfDay.DAY), DELTA);
        assertEquals(0.6 / 0.9, picker.getChance(Rarity.RARE, new GoldWormBait(), TimeOfDay.DAY), DELTA);
    }

    @Test
    void guaranteedBaitsAlwaysGiveTheirRarity() {
        CatchPicker picker = makePicker(3);
        for (int i = 0; i < 50; i++) {
            assertEquals(Rarity.RARE, picker.pickFish(new BlueBait(), TimeOfDay.DAY).getRarity());
            assertEquals(Rarity.SUPER_RARE, picker.pickFish(new MegaBait(), TimeOfDay.NIGHT).getRarity());
        }
    }

    @Test
    void wormBaitOnlyGivesRareOrSuperRare() {
        CatchPicker picker = makePicker(4);
        for (int i = 0; i < 100; i++) {
            Rarity rarity = picker.pickFish(new WormBait(), TimeOfDay.AFTERNOON).getRarity();
            assertTrue(rarity == Rarity.RARE || rarity == Rarity.SUPER_RARE);
        }
    }

    @Test
    void onlyFishFromThisTimePeriodBite() {
        CatchPicker picker = makePicker(5);
        for (int i = 0; i < 100; i++) {
            assertTrue(picker.pickFish(new NormalBait(), TimeOfDay.NIGHT).isActiveAt(TimeOfDay.NIGHT));
        }
    }

    @Test
    void normalBaitIsMostlyCommon() {
        CatchPicker picker = makePicker(6);
        int common = 0;
        for (int i = 0; i < 2000; i++) {
            if (picker.pickFish(new NormalBait(), TimeOfDay.DAY).getRarity() == Rarity.COMMON) {
                common++;
            }
        }
        assertTrue(common > 1200 && common < 1440, "common: " + common);
    }

    @Test
    void nothingBitesWhenNoFishFit() {
        ArrayList<Fish> fish = new ArrayList<>();
        fish.add(new TestFish("C", Rarity.COMMON, TimeOfDay.DAY));
        CatchPicker picker = new CatchPicker(new FishCatalog(fish), new Random(7));
        assertNull(picker.pickFish(new MegaBait(), TimeOfDay.DAY));
        assertNull(picker.pickFish(new NormalBait(), TimeOfDay.NIGHT));
        assertEquals(0.0, picker.getChance(Rarity.COMMON, new NormalBait(), TimeOfDay.NIGHT), DELTA);
    }

    @Test
    void realCatalogAlwaysHasSomethingForEveryBait() {
        CatchPicker picker = new CatchPicker(new FishCatalog(), new Random(8));
        for (TimeOfDay time : TimeOfDay.values()) {
            assertTrue(picker.pickFish(new NormalBait(), time) != null);
            assertTrue(picker.pickFish(new BlueBait(), time) != null);
            assertTrue(picker.pickFish(new WormBait(), time) != null);
            assertTrue(picker.pickFish(new MegaBait(), time) != null);
            assertTrue(picker.pickFish(new GoldWormBait(), time) != null);
        }
    }
}
