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
        clock.setTimeOfDay(TimeOfDay.DAWN);
        assertEquals(TimeOfDay.DAWN, state.getClock().getTimeOfDay());
    }

    @Test
    void systemClockReadsTheComputerTime() {
        TimeOfDay before = TimeOfDay.from(LocalTime.now());
        TimeOfDay actual = new SystemGameClock().getTimeOfDay();
        TimeOfDay after = TimeOfDay.from(LocalTime.now());
        assertTrue(actual == before || actual == after);
    }

    @Test
    void defaultCatalogLeavesSpecialCatchesOutOfTheCollection() {
        FishCatalog catalog = FishCatalog.createDefault();
        assertEquals(catalog.getAllFish().size() - 1, catalog.getCollectibleCount());
        List<String> names = catalog.getAllFish().stream().map(Fish::getName).toList();
        assertEquals(names.size(), names.stream().collect(Collectors.toSet()).size(), "fish names must be unique");
    }

    @Test
    void emptyCatalogIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FishCatalog(List.of()));
    }
}
