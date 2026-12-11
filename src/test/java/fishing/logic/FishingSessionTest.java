package fishing.logic;

import fishing.TestFish;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.BlueBait;
import fishing.model.bait.MegaBait;
import fishing.model.bait.NormalBait;
import fishing.model.bait.WormBait;
import fishing.model.fish.Fish;
import fishing.model.fish.Wormfish;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingSessionTest {
    private GameState makeGame(Fish fish) {
        ArrayList<Fish> list = new ArrayList<>();
        list.add(fish);
        GameState game = new GameState(new FishCatalog(list), new Random(1));
        game.getClock().setFixedTime(TimeOfDay.DAY);
        return game;
    }

    private GameState makeCommonGame() {
        return makeGame(new TestFish("Carp", Rarity.COMMON));
    }

    private void cast(FishingSession session, double holdTime) {
        session.pressMouse();
        session.update(holdTime);
        session.releaseMouse();
    }

    private void waitForBite(FishingSession session) {
        for (int i = 0; i < 1200 && session.getPhase() == FishingPhase.WAITING; i++) {
            session.update(0.01);
        }
    }

    private void winFight(FishingSession session) {
        for (int i = 0; i < 2000 && session.getPhase() == FishingPhase.FIGHTING; i++) {
            if (session.getMinigame().getBarPosition() < 0.5) {
                session.pressMouse();
            } else {
                session.releaseMouse();
            }
            session.update(0.01);
        }
        session.releaseMouse();
    }

    private void catchOne(FishingSession session, double holdTime) {
        cast(session, holdTime);
        waitForBite(session);
        session.pressMouse();
        session.releaseMouse();
        winFight(session);
    }

    @Test
    void holdingTheMouseChargesAndLettingGoCasts() {
        FishingSession session = new FishingSession(makeCommonGame());
        assertEquals(FishingPhase.READY, session.getPhase());
        session.pressMouse();
        assertEquals(FishingPhase.CHARGING, session.getPhase());
        session.update(0.2);
        session.releaseMouse();
        assertEquals(FishingPhase.WAITING, session.getPhase());
    }

    @Test
    void aFishTakesTheBaitAfterWaiting() {
        FishingSession session = new FishingSession(makeCommonGame());
        cast(session, 0.2);
        waitForBite(session);
        assertEquals(FishingPhase.BITE, session.getPhase());
        assertNotNull(session.getHookedFish());
        assertNull(session.getMinigame());
    }

    @Test
    void clickingDuringTheBiteStartsTheMinigame() {
        FishingSession session = new FishingSession(makeCommonGame());
        cast(session, 0.2);
        waitForBite(session);
        session.pressMouse();
        assertEquals(FishingPhase.FIGHTING, session.getPhase());
        assertNotNull(session.getMinigame());
    }

    @Test
    void notClickingInTimeLetsTheFishSwimAway() {
        FishingSession session = new FishingSession(makeCommonGame());
        cast(session, 0.2);
        waitForBite(session);
        session.update(Rarity.COMMON.getHookWindow() + 0.01);
        assertEquals(FishingPhase.LOST, session.getPhase());
        session.pressMouse();
        assertEquals(FishingPhase.READY, session.getPhase());
    }

    @Test
    void clickingWhileWaitingReelsIn() {
        FishingSession session = new FishingSession(makeCommonGame());
        cast(session, 0.2);
        session.update(1.0);
        session.pressMouse();
        assertEquals(FishingPhase.READY, session.getPhase());
        session.releaseMouse();
        assertEquals(FishingPhase.READY, session.getPhase());
    }

    @Test
    void winningTheFightCatchesTheFish() {
        GameState game = makeCommonGame();
        FishingSession session = new FishingSession(game);
        catchOne(session, 0.2);
        assertEquals(FishingPhase.CAUGHT, session.getPhase());
        assertEquals(10, session.getLastPoints());
        assertEquals(10, game.getPlayer().getPoints());
        assertTrue(session.isLastCatchNew());
        assertEquals(1, game.getCollection().getSpeciesCaught());
        session.pressMouse();
        assertEquals(FishingPhase.READY, session.getPhase());
    }

    @Test
    void secondCatchIsNotNew() {
        GameState game = makeCommonGame();
        FishingSession session = new FishingSession(game);
        catchOne(session, 0.2);
        session.pressMouse();
        session.releaseMouse();
        catchOne(session, 0.2);
        assertEquals(10, session.getLastPoints());
        assertFalse(session.isLastCatchNew());
    }

    @Test
    void castBonusDoublesTheNextCatch() {
        GameState game = makeCommonGame();
        FishingSession session = new FishingSession(game);
        assertTrue(session.isBonusWindowOpen());
        catchOne(session, 0.45);
        assertTrue(session.wasLastCatchDoubled());
        assertEquals(20, session.getLastPoints());
        assertFalse(session.hasCastBonus());
    }

    @Test
    void missedBonusWindowOnlyComesBackAfterACatch() {
        FishingSession session = new FishingSession(makeCommonGame());
        cast(session, 0.2);
        assertFalse(session.isBonusWindowOpen());
        assertFalse(session.hasCastBonus());
        session.pressMouse();
        session.releaseMouse();
        cast(session, 0.45);
        assertFalse(session.hasCastBonus());
        waitForBite(session);
        session.pressMouse();
        session.releaseMouse();
        winFight(session);
        assertFalse(session.wasLastCatchDoubled());
        assertTrue(session.isBonusWindowOpen());
    }

    @Test
    void castBonusStaysUntilAFishIsCaught() {
        FishingSession session = new FishingSession(makeCommonGame());
        cast(session, 0.45);
        assertTrue(session.hasCastBonus());
        session.pressMouse();
        session.releaseMouse();
        assertTrue(session.hasCastBonus());
        catchOne(session, 0.2);
        assertTrue(session.wasLastCatchDoubled());
    }

    @Test
    void castBonusGivesTwoBaitsForABaitFish() {
        GameState game = makeGame(new Wormfish());
        game.getPlayer().getInventory().addBait(new BlueBait(), 1);
        game.getPlayer().equipBait(new BlueBait());
        FishingSession session = new FishingSession(game);
        catchOne(session, 0.45);
        assertEquals(FishingPhase.CAUGHT, session.getPhase());
        assertEquals(2, game.getPlayer().getInventory().getCount(new WormBait()));
        assertEquals(0, game.getPlayer().getPoints());
    }

    @Test
    void baitIsUsedWhenAFishBites() {
        GameState game = makeGame(new TestFish("Rare one", Rarity.RARE));
        game.getPlayer().getInventory().addBait(new BlueBait(), 1);
        game.getPlayer().equipBait(new BlueBait());
        FishingSession session = new FishingSession(game);
        cast(session, 0.2);
        waitForBite(session);
        assertEquals(0, game.getPlayer().getInventory().getCount(new BlueBait()));
        assertTrue(game.getPlayer().getEquippedBait() instanceof NormalBait);
    }

    @Test
    void nothingBitesTheWrongBait() {
        GameState game = makeCommonGame();
        game.getPlayer().getInventory().addBait(new MegaBait(), 1);
        game.getPlayer().equipBait(new MegaBait());
        FishingSession session = new FishingSession(game);
        cast(session, 0.2);
        waitForBite(session);
        assertEquals(FishingPhase.READY, session.getPhase());
        assertEquals(1, game.getPlayer().getInventory().getCount(new MegaBait()));
    }

    @Test
    void nothingBitesOutsideTheFishTimePeriod() {
        GameState game = makeCommonGame();
        game.getClock().setFixedTime(TimeOfDay.NIGHT);
        FishingSession session = new FishingSession(game);
        cast(session, 0.2);
        waitForBite(session);
        assertEquals(FishingPhase.READY, session.getPhase());
    }

    @Test
    void spaceShocksDuringTheFight() {
        FishingSession session = new FishingSession(makeCommonGame());
        assertFalse(session.pressSpace());
        cast(session, 0.2);
        waitForBite(session);
        session.pressMouse();
        session.releaseMouse();
        double before = session.getMinigame().getProgress();
        assertTrue(session.pressSpace());
        assertTrue(session.getMinigame().getProgress() > before);
        assertFalse(session.pressSpace());
    }

    @Test
    void runningOutOfTimeLosesTheFish() {
        FishingSession session = new FishingSession(makeCommonGame());
        cast(session, 0.2);
        waitForBite(session);
        session.pressMouse();
        for (int i = 0; i < 2100 && session.getPhase() == FishingPhase.FIGHTING; i++) {
            session.update(0.01);
        }
        assertEquals(FishingPhase.LOST, session.getPhase());
    }

    @Test
    void idleOnlyWhenNoCastIsGoing() {
        FishingSession session = new FishingSession(makeCommonGame());
        assertTrue(session.isIdle());
        session.pressMouse();
        assertFalse(session.isIdle());
        session.releaseMouse();
        assertFalse(session.isIdle());
    }
}
