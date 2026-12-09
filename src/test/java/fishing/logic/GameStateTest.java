package fishing.logic;

import fishing.model.TimeOfDay;
import fishing.model.bait.NormalBait;
import fishing.model.fish.Fish;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStateTest {

    @Test
    void newGameStartsEmpty() {
        GameState state = GameState.createNewGame();
        assertEquals(GameState.STARTING_POINTS, state.getPlayer().getPoints());
        assertEquals(new NormalBait(), state.getPlayer().getEquippedBait());
        assertEquals(0, state.getCollection().getSpeciesCaught());
        assertFalse(state.isCollectionComplete());
    }

    @Test
    void collectionIsCompleteWhenEveryCollectibleFishIsCaught() {
        GameState state = GameState.createNewGame();
        for (Fish fish : state.getCatalog().getCollectibleFish()) {
            state.getCollection().record(fish);
        }
        assertTrue(state.isCollectionComplete());
    }

    @Test
    void clockCanBeSwappedForDemoMode() {
        GameState state = GameState.createNewGame();
        FixedGameClock clock = new FixedGameClock(TimeOfDay.NIGHT);
        state.setClock(clock);
        assertEquals(TimeOfDay.NIGHT, state.getClock().getTimeOfDay());
        clock.setTimeOfDay(TimeOfDay.AFTERNOON);
        assertEquals(TimeOfDay.AFTERNOON, state.getClock().getTimeOfDay());
    }

    @Test
    void systemClockReadsTheComputerTime() {
        TimeOfDay before = TimeOfDay.from(LocalTime.now());
        TimeOfDay actual = new SystemGameClock().getTimeOfDay();
        TimeOfDay after = TimeOfDay.from(LocalTime.now());
        assertTrue(actual == before || actual == after);
    }

    @Test
    void defaultCatalogHasThirtyCollectibleFish() {
        FishCatalog catalog = FishCatalog.createDefault();
        assertEquals(30, catalog.getCollectibleCount());
        assertEquals(30, catalog.getAllFish().size());
        List<String> names = catalog.getAllFish().stream().map(Fish::getName).toList();
        assertEquals(names.size(), names.stream().collect(Collectors.toSet()).size(), "fish names must be unique");
    }

    @Test
    void everyPeriodHasFishAndRaritiesMatchTheDesign() {
        FishCatalog catalog = FishCatalog.createDefault();
        // Day: Common/Rare/SR
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.DAY) && f.getRarity() == fishing.model.Rarity.COMMON));
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.DAY) && f.getRarity() == fishing.model.Rarity.RARE));
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.DAY) && f.getRarity() == fishing.model.Rarity.SUPER_RARE));
        // Afternoon: Common/Rare/SR
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.AFTERNOON) && f.getRarity() == fishing.model.Rarity.COMMON));
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.AFTERNOON) && f.getRarity() == fishing.model.Rarity.RARE));
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.AFTERNOON) && f.getRarity() == fishing.model.Rarity.SUPER_RARE));
        // Night: Common/Rare/SR/SSR
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.NIGHT) && f.getRarity() == fishing.model.Rarity.COMMON));
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.NIGHT) && f.getRarity() == fishing.model.Rarity.RARE));
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.NIGHT) && f.getRarity() == fishing.model.Rarity.SUPER_RARE));
        assertTrue(catalog.getCollectibleFish().stream().anyMatch(f -> f.isActiveAt(TimeOfDay.NIGHT) && f.getRarity() == fishing.model.Rarity.SSR));
    }

    @Test
    void emptyCatalogIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FishCatalog(List.of()));
    }
}
