package fishing.logic;

import fishing.TestFish;
import fishing.model.Rarity;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.HidingBehavior;
import fishing.model.behavior.TrickingBehavior;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LineBalanceMinigameTest {
    private static final double DELTA = 0.000001;

    private LineBalanceMinigame makeGame(ArrayList<FishBehavior> behaviors) {
        return new LineBalanceMinigame(new TestFish("Still", Rarity.COMMON, behaviors), behaviors);
    }

    private LineBalanceMinigame makeStillGame() {
        return makeGame(new ArrayList<FishBehavior>());
    }

    @Test
    void startsInTheMiddle() {
        LineBalanceMinigame game = makeStillGame();
        assertEquals(LineBalanceMinigame.START_PROGRESS, game.getProgress(), DELTA);
        assertEquals(LineBalanceMinigame.TIME_LIMIT, game.getTimeLeft(), DELTA);
        assertTrue(game.isFishInBar());
        assertFalse(game.isOver());
    }

    @Test
    void progressFillsWhileFishIsInTheZone() {
        LineBalanceMinigame game = makeStillGame();
        game.update(0.01, true);
        game.update(0.01, false);
        assertTrue(game.getProgress() > LineBalanceMinigame.START_PROGRESS);
    }

    @Test
    void stillFishIsCaughtEventually() {
        LineBalanceMinigame game = makeStillGame();
        boolean hold = true;
        for (int i = 0; i < 2000 && !game.isOver(); i++) {
            hold = game.getBarPosition() < 0.5;
            game.update(0.01, hold);
        }
        assertTrue(game.isCaught());
        assertEquals(1.0, game.getProgress(), DELTA);
    }

    @Test
    void fishSwimsAwayWhenTimeRunsOut() {
        LineBalanceMinigame game = makeStillGame();
        for (int i = 0; i < 2100 && !game.isOver(); i++) {
            game.update(0.01, true);
        }
        assertTrue(game.isEscaped());
        assertFalse(game.isCaught());
        assertEquals(0, game.getTimeLeft(), DELTA);
    }

    @Test
    void emptyProgressDoesNotEndTheFight() {
        LineBalanceMinigame game = makeStillGame();
        for (int i = 0; i < 500; i++) {
            game.update(0.01, true);
        }
        assertEquals(0, game.getProgress(), DELTA);
        assertFalse(game.isOver());
    }

    @Test
    void zoneRisesWhenHeldAndFallsWhenLetGo() {
        LineBalanceMinigame game = makeStillGame();
        game.update(0.2, true);
        assertTrue(game.getBarPosition() > 0.5);
        LineBalanceMinigame other = makeStillGame();
        other.update(0.2, false);
        assertTrue(other.getBarPosition() < 0.5);
    }

    @Test
    void zoneStaysOnTheTrack() {
        LineBalanceMinigame game = makeStillGame();
        for (int i = 0; i < 300; i++) {
            game.update(0.01, true);
        }
        assertEquals(1 - game.getBarSize() / 2, game.getBarPosition(), DELTA);
        for (int i = 0; i < 300; i++) {
            game.update(0.01, false);
        }
        assertTrue(game.getBarPosition() >= game.getBarSize() / 2 - DELTA);
    }

    @Test
    void shockAddsProgressInTheZone() {
        LineBalanceMinigame game = makeStillGame();
        assertTrue(game.canShock());
        assertTrue(game.shock());
        assertEquals(LineBalanceMinigame.START_PROGRESS + LineBalanceMinigame.SHOCK_BOOST, game.getProgress(), DELTA);
        assertFalse(game.canShock());
        assertFalse(game.shock());
        assertEquals(LineBalanceMinigame.SHOCK_COOLDOWN, game.getShockCooldown(), DELTA);
    }

    @Test
    void shockCooldownIsThreeSeconds() {
        LineBalanceMinigame game = makeStillGame();
        game.shock();
        for (int i = 0; i < 29; i++) {
            game.update(0.1, game.getBarPosition() < 0.5);
        }
        assertFalse(game.canShock());
        game.update(0.11, game.getBarPosition() < 0.5);
        assertTrue(game.canShock());
    }

    @Test
    void shockOutsideTheZoneIsWasted() {
        LineBalanceMinigame game = makeStillGame();
        for (int i = 0; i < 100; i++) {
            game.update(0.01, true);
        }
        assertFalse(game.isFishInBar());
        double before = game.getProgress();
        assertTrue(game.shock());
        assertEquals(before, game.getProgress(), DELTA);
        assertFalse(game.canShock());
    }

    @Test
    void shocksCanCatchTheFish() {
        LineBalanceMinigame game = makeStillGame();
        for (int i = 0; i < 4; i++) {
            game.shock();
            for (int j = 0; j < 31 && !game.isOver(); j++) {
                game.update(0.1, game.getBarPosition() < 0.5);
            }
        }
        assertTrue(game.isCaught());
    }

    @Test
    void hidingAndTrickingChangeHowTheFishLooks() {
        ArrayList<FishBehavior> behaviors = new ArrayList<>();
        behaviors.add(new HidingBehavior(1.0, 2.0));
        behaviors.add(new TrickingBehavior(2, 2.0, 1.2, new Random(1)));
        LineBalanceMinigame game = makeGame(behaviors);
        assertEquals(1.0, game.getFishOpacity(), DELTA);
        game.update(1.5, false);
        assertEquals(0.0, game.getFishOpacity(), DELTA);
        assertTrue(game.getGhostClones().size() <= 2);
    }

    @Test
    void plainFishHasNoClones() {
        LineBalanceMinigame game = makeStillGame();
        assertTrue(game.getGhostClones().isEmpty());
        assertEquals(1.0, game.getFishOpacity(), DELTA);
    }
}
