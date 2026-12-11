package fishing.logic;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.NormalBait;
import fishing.model.fish.Fish;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStateTest {
    @Test
    void newGameStartsEmpty() {
        GameState game = new GameState();
        assertEquals(0, game.getPlayer().getPoints());
        assertTrue(game.getPlayer().getEquippedBait() instanceof NormalBait);
        assertEquals(0, game.getCollection().getSpeciesCaught());
        assertFalse(game.isCollectionComplete());
    }

    @Test
    void collectionCompleteWhenEveryFishIsCaught() {
        GameState game = new GameState();
        for (Fish fish : game.getCatalog().getAllFish()) {
            game.getCollection().addCatch(fish);
        }
        assertTrue(game.isCollectionComplete());
    }

    @Test
    void fixedTimeOverridesTheClock() {
        GameClock clock = new GameClock();
        clock.setFixedTime(TimeOfDay.NIGHT);
        assertEquals(TimeOfDay.NIGHT, clock.getTimeOfDay());
        clock.setFixedTime(TimeOfDay.AFTERNOON);
        assertEquals(TimeOfDay.AFTERNOON, clock.getTimeOfDay());
    }

    @Test
    void clockUsesComputerTime() {
        GameClock clock = new GameClock();
        TimeOfDay before = TimeOfDay.fromTime(LocalTime.now());
        TimeOfDay actual = clock.getTimeOfDay();
        TimeOfDay after = TimeOfDay.fromTime(LocalTime.now());
        assertTrue(actual == before || actual == after);
    }

    @Test
    void thereAre30Fish() {
        FishCatalog catalog = new FishCatalog();
        assertEquals(30, catalog.getFishCount());
        int[] counts = new int[Rarity.values().length];
        for (Fish fish : catalog.getAllFish()) {
            counts[fish.getRarity().ordinal()]++;
        }
        assertEquals(15, counts[Rarity.COMMON.ordinal()]);
        assertEquals(7, counts[Rarity.RARE.ordinal()]);
        assertEquals(6, counts[Rarity.SUPER_RARE.ordinal()]);
        assertEquals(2, counts[Rarity.SSR.ordinal()]);
    }

    @Test
    void fishNamesAndPicturesAreUnique() {
        ArrayList<String> names = new ArrayList<>();
        ArrayList<String> pictures = new ArrayList<>();
        for (Fish fish : new FishCatalog().getAllFish()) {
            assertFalse(names.contains(fish.getName()), "duplicate name: " + fish.getName());
            assertFalse(pictures.contains(fish.getImageFile()), "duplicate picture: " + fish.getImageFile());
            names.add(fish.getName());
            pictures.add(fish.getImageFile());
        }
    }

    @Test
    void everyTimePeriodHasCommonAndRareFish() {
        FishCatalog catalog = new FishCatalog();
        for (TimeOfDay time : TimeOfDay.values()) {
            boolean common = false;
            boolean rare = false;
            for (Fish fish : catalog.getAllFish()) {
                if (fish.isActiveAt(time) && fish.getRarity() == Rarity.COMMON) {
                    common = true;
                }
                if (fish.isActiveAt(time) && fish.getRarity() == Rarity.RARE) {
                    rare = true;
                }
            }
            assertTrue(common && rare, time.getDisplayName());
        }
    }

    @Test
    void emptyCatalogNotAllowed() {
        assertThrows(IllegalArgumentException.class, () -> new FishCatalog(new ArrayList<Fish>()));
    }
}
