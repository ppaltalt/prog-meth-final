package fishing.logic;

import fishing.TestFish;
import fishing.model.CastZone;
import fishing.model.CatchReward;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.NormalBait;
import fishing.model.bait.RareBait;
import fishing.model.fish.Fish;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingSessionTest {

    private static final double DT = 0.016;

    private final List<String> events = new ArrayList<>();
    private GameState state;
    private FishingSession session;

    @BeforeEach
    void setUp() {
        TestFish easyFish = new TestFish("Easy", Rarity.COMMON, List.of((dt, position) -> 0.1 - position));
        state = newState(new FishCatalog(List.of(easyFish)));
        session = newSession(state);
    }

    private static GameState newState(FishCatalog catalog) {
        return new GameState(new Player(0), catalog, Shop.createDefault(),
                new FixedGameClock(TimeOfDay.DAY), new Random(42));
    }

    private FishingSession newSession(GameState gameState) {
        FishingSession newSession = new FishingSession(gameState);
        newSession.addListener(new FishingEventListener() {
            @Override
            public void onCast(CastZone zone) {
                events.add("cast");
            }

            @Override
            public void onBite(Fish fish) {
                events.add("bite");
            }

            @Override
            public void onHooked(Fish fish) {
                events.add("hooked");
            }

            @Override
            public void onCaught(CatchReward reward) {
                events.add("caught");
            }

            @Override
            public void onLost(String reason) {
                events.add("lost");
            }
        });
        return newSession;
    }

    private void cast() {
        session.pressSpace();
        session.update(0.3);
        session.releaseSpace();
    }

    private void waitWhile(FishingPhase phase, double maxSeconds) {
        for (double t = 0; t < maxSeconds && session.getPhase() == phase; t += DT) {
            session.update(DT);
        }
    }

    @Test
    void lineTimeCountsOnlyWhileTheLineIsInTheWater() {
        assertEquals(0, session.getLineTime());
        session.pressSpace();
        session.update(0.3);
        assertEquals(0, session.getLineTime(), "charging does not count");
        session.releaseSpace();
        session.update(1.0);
        assertEquals(1.0, session.getLineTime(), 1e-9);
        session.reset();
        assertEquals(0, session.getLineTime());
    }

    @Test
    void lineTimeStopsWhenTheCastEnds() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        waitWhile(FishingPhase.BITE, 10);
        assertEquals(FishingPhase.LOST, session.getPhase());
        double atEnd = session.getLineTime();
        assertTrue(atEnd > 0);
        session.update(2.0);
        assertEquals(atEnd, session.getLineTime(), 1e-9);
    }

    @Test
    void startsReady() {
        assertEquals(FishingPhase.READY, session.getPhase());
    }

    @Test
    void holdingAndReleasingSpaceCasts() {
        session.pressSpace();
        assertEquals(FishingPhase.CHARGING, session.getPhase());
        session.update(0.3);
        session.releaseSpace();
        assertEquals(FishingPhase.WAITING, session.getPhase());
        assertEquals(CastZone.OPEN_WATER, session.getCastZone());
        assertEquals(List.of("cast"), events);
    }

    @Test
    void releasingNearTheTopOfTheMeterCastsDeep() {
        session.pressSpace();
        session.update(CastMeter.SWEEP_SECONDS / 2 * 0.95);
        session.releaseSpace();
        assertEquals(CastZone.DEEP, session.getCastZone());
    }

    @Test
    void pressingTooEarlyReelsInAndKeepsTheBait() {
        state.getPlayer().getInventory().add(new RareBait(), 1);
        state.getPlayer().equipBait(new RareBait());
        cast();
        session.releaseSpace();
        session.pressSpace();
        assertEquals(FishingPhase.READY, session.getPhase());
        assertEquals(1, state.getPlayer().getInventory().getCount(new RareBait()));
    }

    @Test
    void aFishBitesWithinTheLongestWaitAndUsesTheBait() {
        state.getPlayer().getInventory().add(new RareBait(), 1);
        state.getPlayer().equipBait(new RareBait());
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        assertEquals(FishingPhase.BITE, session.getPhase());
        assertNotNull(session.getHookedFish());
        assertEquals(0, state.getPlayer().getInventory().getCount(new RareBait()));
        assertEquals(new NormalBait(), state.getPlayer().getEquippedBait());
    }

    @Test
    void missingTheHookWindowLosesTheFish() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.update(Rarity.COMMON.getHookWindowSeconds() + 0.01);
        assertEquals(FishingPhase.LOST, session.getPhase());
        assertTrue(events.contains("lost"));
    }

    @Test
    void hookingInTimeStartsTheFight() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressSpace();
        assertEquals(FishingPhase.FIGHTING, session.getPhase());
        assertNotNull(session.getMinigame());
        assertTrue(events.contains("hooked"));
    }

    @Test
    void winningTheFightGivesPointsAndFillsTheCollection() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressSpace();
        session.releaseSpace();
        waitWhile(FishingPhase.FIGHTING, 20);

        assertEquals(FishingPhase.CAUGHT, session.getPhase());
        int points = state.getPlayer().getPoints();
        assertTrue(points >= Rarity.COMMON.getMinPoints() && points <= Rarity.COMMON.getMaxPoints());
        assertEquals(1, state.getCollection().getSpeciesCaught());
        assertEquals(points, session.getLastReward().points());
        assertTrue(events.contains("caught"));

        session.pressSpace();
        assertEquals(FishingPhase.READY, session.getPhase());
    }

    @Test
    void nothingBitingResetsWithoutUsingBait() {
        state = newState(new FishCatalog(List.of(new TestFish("Night only", Rarity.COMMON, TimeOfDay.NIGHT))));
        session = newSession(state);
        state.getPlayer().getInventory().add(new RareBait(), 1);
        state.getPlayer().equipBait(new RareBait());
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        assertEquals(FishingPhase.READY, session.getPhase());
        assertEquals(1, state.getPlayer().getInventory().getCount(new RareBait()));
    }

    @Test
    void heldSpaceIsOnlyCountedOnce() {
        session.pressSpace();
        session.pressSpace();
        assertEquals(FishingPhase.CHARGING, session.getPhase());
    }
}
