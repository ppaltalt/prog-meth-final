package fishing.model.fish;

import fishing.TestFish;
import fishing.logic.FishCatalog;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.GoldWormBait;
import fishing.model.bait.WormBait;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishTest {
    @Test
    void pointsUseTheDiscoveryFormula() {
        TestFish rare = new TestFish("R", Rarity.RARE);
        assertEquals(50, rare.getPoints(0, false));
        assertEquals(54, rare.getPoints(1, false));
        assertEquals(90, rare.getPoints(10, false));
        TestFish common = new TestFish("C", Rarity.COMMON);
        assertEquals(12, common.getPoints(3, false));
        TestFish ssr = new TestFish("S", Rarity.SSR);
        assertEquals(3320, ssr.getPoints(29, false));
    }

    @Test
    void castBonusDoublesThePoints() {
        TestFish rare = new TestFish("R", Rarity.RARE);
        assertEquals(108, rare.getPoints(1, true));
    }

    @Test
    void normalFishGivesPoints() {
        Player player = new Player(0);
        int points = new TestFish("C", Rarity.COMMON).onCaught(player, 0, false);
        assertEquals(10, points);
        assertEquals(10, player.getPoints());
    }

    @Test
    void goldfishIsWorth300() {
        Goldfish goldfish = new Goldfish();
        assertEquals(Rarity.RARE, goldfish.getRarity());
        assertEquals(300, goldfish.getBasePoints());
        assertEquals(324, goldfish.getPoints(1, false));
    }

    @Test
    void wormfishGivesBaitInsteadOfPoints() {
        Player player = new Player(0);
        Wormfish wormfish = new Wormfish();
        assertEquals(0, wormfish.onCaught(player, 5, false));
        assertEquals(0, player.getPoints());
        assertEquals(1, player.getInventory().getCount(new WormBait()));
        wormfish.onCaught(player, 5, true);
        assertEquals(3, player.getInventory().getCount(new WormBait()));
        assertTrue(wormfish.getCatchMessage(0, true).contains("2x"));
    }

    @Test
    void goldWormfishGivesGoldBait() {
        Player player = new Player(0);
        GoldWormfish fish = new GoldWormfish();
        assertEquals(Rarity.SUPER_RARE, fish.getRarity());
        fish.onCaught(player, 0, true);
        assertEquals(2, player.getInventory().getCount(new GoldWormBait()));
        assertEquals(0, player.getPoints());
    }

    @Test
    void fishOnlyBitesInItsTimePeriod() {
        TestFish fish = new TestFish("N", Rarity.COMMON, TimeOfDay.NIGHT);
        assertTrue(fish.isActiveAt(TimeOfDay.NIGHT));
        assertFalse(fish.isActiveAt(TimeOfDay.DAY));
        assertFalse(fish.isActiveAt(TimeOfDay.AFTERNOON));
    }

    @Test
    void everyFishHasBehaviorsAndAPicture() {
        Random random = new Random(1);
        for (Fish fish : new FishCatalog().getAllFish()) {
            ArrayList<FishBehavior> behaviors = fish.createBehaviors(random);
            assertFalse(behaviors.isEmpty(), fish.getName());
            assertNotNull(getClass().getResource("/images/Fish/" + fish.getImageFile()), fish.getName());
            assertFalse(fish.getDescription().isEmpty());
        }
    }

    @Test
    void everyFishUsesTheBehaviorSetFromTheTable() {
        Random random = new Random(2);
        for (Fish fish : new FishCatalog().getAllFish()) {
            BehaviorSet expected = BehaviorSet.forFish(fish.getRarity(), fish.getTime());
            ArrayList<FishBehavior> fromFish = fish.createBehaviors(random);
            ArrayList<FishBehavior> fromSet = expected.createBehaviors(random);
            assertEquals(fromSet.size(), fromFish.size(), fish.getName());
            for (int i = 0; i < fromSet.size(); i++) {
                assertEquals(fromSet.get(i).getClass(), fromFish.get(i).getClass(), fish.getName());
            }
        }
    }
}
