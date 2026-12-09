package fishing.model.fish;

import fishing.TestFish;
import fishing.logic.FishCatalog;
import fishing.model.CatchReward;
import fishing.model.FishCollection;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.GoldWormBait;
import fishing.model.bait.WormBait;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishTest {

    @Test
    void noTimesMeansAllDay() {
        TestFish fish = new TestFish("All day", Rarity.COMMON);
        for (TimeOfDay time : TimeOfDay.values()) {
            assertTrue(fish.isActiveAt(time));
        }
    }

    @Test
    void onlyActiveAtItsTimes() {
        TestFish fish = new TestFish("Night", Rarity.RARE, TimeOfDay.NIGHT);
        assertTrue(fish.isActiveAt(TimeOfDay.NIGHT));
        assertFalse(fish.isActiveAt(TimeOfDay.DAY));
    }

    @Test
    void pointsUseTheRarityBaseAndTheDiscoveryBonus() {
        for (Rarity rarity : Rarity.values()) {
            TestFish fish = new TestFish("F", rarity);
            assertEquals(rarity.getBasePoints(), fish.pointsFor(0, false));
        }
        TestFish common = new TestFish("C", Rarity.COMMON);
        assertEquals(10, common.pointsFor(0, false));
        assertEquals(14, common.pointsFor(5, false));
        assertEquals(28, common.pointsFor(5, true));
    }

    @Test
    void goldfishOverridesItsBasePoints() {
        Goldfish goldfish = new Goldfish();
        assertEquals(Rarity.RARE, goldfish.getRarity());
        assertEquals(Goldfish.BASE_POINTS, goldfish.getBasePoints());
        assertEquals(100, goldfish.pointsFor(0, false));
    }

    @Test
    void catchingAFishGivesPointsAndRecordsIt() {
        TestFish fish = new TestFish("Carp", Rarity.COMMON);
        Player player = new Player(0);
        FishCollection collection = new FishCollection();

        CatchReward first = fish.onCaught(player, collection, new Random(2));
        CatchReward second = fish.onCaught(player, collection, new Random(3));

        assertTrue(first.newSpecies());
        assertFalse(second.newSpecies());
        assertEquals(first.points() + second.points(), player.getPoints());
        assertEquals(2, collection.getCatchCount(fish));
    }

    @Test
    void castBonusDoublesThePoints() {
        TestFish fish = new TestFish("Carp", Rarity.COMMON);
        Player player = new Player(0);
        FishCollection collection = new FishCollection();

        CatchReward reward = fish.onCaught(player, collection, new Random(1), true);

        assertEquals(20, reward.points());
        assertEquals(20, player.getPoints());
    }

    @Test
    void wormfishGivesWormBaitAndCountsTowardTheCollection() {
        Wormfish wormfish = new Wormfish();
        Player player = new Player(0);
        FishCollection collection = new FishCollection();

        CatchReward reward = wormfish.onCaught(player, collection, new Random(4));

        assertEquals(0, reward.points());
        assertEquals(0, player.getPoints());
        assertEquals(1, player.getInventory().getCount(new WormBait()));
        assertEquals(1, collection.getSpeciesCaught());
        assertTrue(reward.newSpecies());
        assertTrue(wormfish.isCollectible());
    }

    @Test
    void castBonusDoublesTheBaitFromWormfish() {
        GoldWormfish goldWormfish = new GoldWormfish();
        Player player = new Player(0);
        FishCollection collection = new FishCollection();

        goldWormfish.onCaught(player, collection, new Random(5), true);

        assertEquals(2, player.getInventory().getCount(new GoldWormBait()));
        assertEquals(1, collection.getSpeciesCaught());
        assertTrue(goldWormfish.isCollectible());
    }

    @Test
    void everyFishInTheGameHasBehavioursAPictureAndADescription() {
        for (Fish fish : FishCatalog.createDefault().getAllFish()) {
            assertFalse(fish.createBehaviors(new Random(5)).isEmpty(), fish.getName());
            assertTrue(fish.getImageFile().endsWith(".png"), fish.getName());
            assertFalse(fish.getDescription().isBlank(), fish.getName());
        }
    }
}
