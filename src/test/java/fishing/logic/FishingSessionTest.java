package fishing.logic;

import fishing.TestFish;
import fishing.model.CatchReward;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.BlueBait;
import fishing.model.bait.NormalBait;
import fishing.model.fish.Fish;
import fishing.model.behavior.FishBehavior;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingSessionTest {

    private static final double DT = 0.016;
    private static final double HALF_SWEEP = CastMeter.SWEEP_SECONDS / 2;

    private final List<String> events = new ArrayList<>();
    private GameState state;
    private FishingSession session;

    @BeforeEach
    void setUp() {
        TestFish easyFish = new TestFish("Easy", Rarity.COMMON, List.of(new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 0.1 - position;
            }
        }));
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
            public void onCast() {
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

    private void holdAndCast(double chargeSeconds) {
        session.pressMouse();
        session.update(chargeSeconds);
        session.releaseMouse();
    }

    private void cast() {
        holdAndCast(0.3);
    }

    private void waitWhile(FishingPhase phase, double maxSeconds) {
        for (double t = 0; t < maxSeconds && session.getPhase() == phase; t += DT) {
            session.update(DT);
        }
    }

    private void waitHookAndLand() {
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressMouse();
        session.releaseMouse();
        waitWhile(FishingPhase.FIGHTING, 20);
    }

    private void hookAndLand() {
        cast();
        waitHookAndLand();
    }

    private void click() {
        session.pressMouse();
        session.releaseMouse();
    }

    @Test
    void lineTimeCountsOnlyWhileTheLineIsInTheWater() {
        assertEquals(0, session.getLineTime());
        session.pressMouse();
        session.update(0.3);
        assertEquals(0, session.getLineTime(), "charging does not count");
        session.releaseMouse();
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
    void holdingAndReleasingTheMouseCasts() {
        session.pressMouse();
        assertEquals(FishingPhase.CHARGING, session.getPhase());
        session.update(0.3);
        session.releaseMouse();
        assertEquals(FishingPhase.WAITING, session.getPhase());
        assertEquals(List.of("cast"), events);
    }

    @Test
    void spaceDoesNotCastOutsideTheFight() {
        session.pressSpace();
        session.releaseSpace();
        assertEquals(FishingPhase.READY, session.getPhase(), "SPACE is only for shocking");
    }

    @Test
    void hittingTheBonusWindowDoublesTheNextCatch() {
        holdAndCast(HALF_SWEEP * 0.70);

        assertTrue(session.hasCastBonus());
        assertFalse(session.isCastBonusWindowOpen());

        waitHookAndLand();

        assertEquals(FishingPhase.CAUGHT, session.getPhase());
        assertEquals(20, state.getPlayer().getPoints());
        assertEquals(20, session.getLastReward().points());
        assertTrue(session.wasLastCatchDoubled(), "the catch card should show the cast bonus");
        assertFalse(session.hasCastBonus());
        assertTrue(session.isCastBonusWindowOpen(), "a catch refreshes the bonus window");
    }

    @Test
    void missingTheBonusWindowUsesItUpForTheNextCast() {
        cast();
        assertFalse(session.isCastBonusWindowOpen());
        assertFalse(session.hasCastBonus());

        click();
        assertEquals(FishingPhase.READY, session.getPhase());

        cast();
        assertFalse(session.isCastBonusWindowOpen(), "the window must not come back before a catch");
    }

    @Test
    void catchingAFishBringsTheBonusWindowBack() {
        cast();
        assertFalse(session.isCastBonusWindowOpen());

        waitHookAndLand();

        assertEquals(FishingPhase.CAUGHT, session.getPhase());
        assertTrue(session.isCastBonusWindowOpen());
    }

    @Test
    void anEarnedBonusSurvivesReelingInEmpty() {
        holdAndCast(HALF_SWEEP * 0.70);
        assertTrue(session.hasCastBonus());

        click();
        assertEquals(FishingPhase.READY, session.getPhase());

        assertTrue(session.hasCastBonus(), "the bonus waits for the next successful catch");
        assertFalse(session.isCastBonusWindowOpen());
    }

    @Test
    void clickingTooEarlyReelsInAndKeepsTheBait() {
        state.getPlayer().getInventory().add(new BlueBait(), 1);
        state.getPlayer().equipBait(new BlueBait());
        cast();
        click();
        assertEquals(FishingPhase.READY, session.getPhase());
        assertEquals(1, state.getPlayer().getInventory().getCount(new BlueBait()));
    }

    @Test
    void aFishBitesWithinTheLongestWaitAndUsesTheBait() {
        TestFish rareFish = new TestFish("Rare easy", Rarity.RARE, List.of(new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 0.1 - position;
            }
        }));
        state = newState(new FishCatalog(List.of(rareFish)));
        session = newSession(state);
        state.getPlayer().getInventory().add(new BlueBait(), 1);
        state.getPlayer().equipBait(new BlueBait());
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        assertEquals(FishingPhase.BITE, session.getPhase());
        assertNotNull(session.getHookedFish());
        assertEquals(0, state.getPlayer().getInventory().getCount(new BlueBait()));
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
    void clickingInTimeStartsTheFight() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressMouse();
        assertEquals(FishingPhase.FIGHTING, session.getPhase());
        assertNotNull(session.getMinigame());
        assertTrue(events.contains("hooked"));
    }

    @Test
    void winningTheFightGivesPointsAndFillsTheCollection() {
        hookAndLand();

        assertEquals(FishingPhase.CAUGHT, session.getPhase());
        int points = state.getPlayer().getPoints();
        assertEquals(Rarity.COMMON.getBasePoints(), points);
        assertEquals(1, state.getCollection().getSpeciesCaught());
        assertEquals(points, session.getLastReward().points());
        assertFalse(session.wasLastCatchDoubled(), "no bonus without a perfect cast");
        assertTrue(events.contains("caught"));

        session.confirmCatch();
        assertEquals(FishingPhase.READY, session.getPhase());
    }

    @Test
    void leftMouseRaisesTheCatchZone() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressMouse();
        session.releaseMouse();
        double before = session.getMinigame().getBarPosition();
        session.pressMouse();
        session.update(0.1);
        assertTrue(session.getMinigame().getBarPosition() > before);
        session.releaseMouse();
    }

    @Test
    void theFightStartsWithTheShockAvailable() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressMouse();
        session.releaseMouse();
        assertEquals(FishingPhase.FIGHTING, session.getPhase());
        assertTrue(session.getMinigame().canShock());
    }

    @Test
    void spaceShocksTheFishDuringTheFight() {
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressMouse();
        session.releaseMouse();
        double before = session.getMinigame().getProgress();
        session.pressSpace();
        assertEquals(before + LineBalanceMinigame.SHOCK_BOOST, session.getMinigame().getProgress(), 1e-9);
    }

    @Test
    void shockingOutsideTheZoneIsWasted() {
        TestFish runner = new TestFish("Runner", Rarity.COMMON, List.of(new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 1.0;
            }
        }));
        state = newState(new FishCatalog(List.of(runner)));
        session = newSession(state);
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        session.pressMouse();
        session.releaseMouse();
        session.update(0.1);
        assertFalse(session.getMinigame().isFishInBar());

        double before = session.getMinigame().getProgress();
        session.pressSpace();
        assertEquals(before, session.getMinigame().getProgress(), 1e-9);
        assertEquals(LineBalanceMinigame.SHOCK_COOLDOWN_SECONDS,
                session.getMinigame().getShockCooldown(), 1e-9);
        assertTrue(session.getMessage().contains("wasted"));
    }

    @Test
    void nothingBitingResetsWithoutUsingBait() {
        state = newState(new FishCatalog(List.of(new TestFish("Night only", Rarity.RARE, TimeOfDay.NIGHT))));
        session = newSession(state);
        state.getPlayer().getInventory().add(new BlueBait(), 1);
        state.getPlayer().equipBait(new BlueBait());
        cast();
        waitWhile(FishingPhase.WAITING, FishingSession.MAX_WAIT_SECONDS + 1);
        assertEquals(FishingPhase.READY, session.getPhase());
        assertEquals(1, state.getPlayer().getInventory().getCount(new BlueBait()));
    }

    @Test
    void heldMouseIsOnlyCountedOnce() {
        session.pressMouse();
        session.pressMouse();
        assertEquals(FishingPhase.CHARGING, session.getPhase());
    }
}
