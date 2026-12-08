package fishing.model.fish;

import fishing.TestFish;
import fishing.logic.FishCatalog;
import fishing.model.CatchReward;
import fishing.model.FishCollection;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.SuperBait;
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
    void pointsStayInTheRarityRange() {
        Random random = new Random(1);
        for (Rarity rarity : Rarity.values()) {
            TestFish fish = new TestFish("F", rarity);
            for (int i = 0; i < 500; i++) {
                int points = fish.rollPoints(random);
                assertTrue(points >= rarity.getMinPoints() && points <= rarity.getMaxPoints());
            }
        }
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
    void superBaitCatchGivesSuperBaitInsteadOfPoints() {
        SuperBaitCatch catchItem = new SuperBaitCatch();
        Player player = new Player(0);
        FishCollection collection = new FishCollection();

        CatchReward reward = catchItem.onCaught(player, collection, new Random(4));

        assertEquals(0, reward.points());
        assertEquals(0, player.getPoints());
        assertEquals(1, player.getInventory().getCount(new SuperBait()));
        assertEquals(0, collection.getSpeciesCaught());
        assertFalse(catchItem.isCollectible());
    }

    @Test
    void everyFishInTheGameHasBehavioursAndAPicture() {
        for (Fish fish : FishCatalog.createDefault().getAllFish()) {
            assertFalse(fish.createBehaviors(new Random(5)).isEmpty(), fish.getName());
            assertTrue(fish.getImageFile().endsWith(".png"), fish.getName());
        }
    }
}
