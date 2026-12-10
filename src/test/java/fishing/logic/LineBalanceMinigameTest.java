package fishing.logic;

import fishing.TestFish;
import fishing.model.Rarity;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.HidingBehavior;
import fishing.model.behavior.TrickingBehavior;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LineBalanceMinigameTest {

    private static final double DT = 0.016;
    private static final FishBehavior STAY_LOW = new FishBehavior() {
        @Override
        public double move(double dt, double position) {
            return 0.1 - position;
        }
    };

    private static LineBalanceMinigame fight(Rarity rarity, FishBehavior... behaviors) {
        return new LineBalanceMinigame(new TestFish("Test", rarity), List.of(behaviors));
    }

    private static MinigameResult runFor(LineBalanceMinigame minigame, double seconds, boolean reeling) {
        for (double t = 0; t < seconds && minigame.getResult() == MinigameResult.IN_PROGRESS; t += DT) {
            minigame.update(DT, reeling);
        }
        return minigame.getResult();
    }

    @Test
    void startsWithTheFishInTheBar() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON);
        assertEquals(LineBalanceMinigame.START_PROGRESS, minigame.getProgress());
        assertEquals(LineBalanceMinigame.FIGHT_SECONDS, minigame.getTimeLeft(), 1e-9);
        assertTrue(minigame.isFishInBar());
    }

    @Test
    void fishInsideTheBarFillsTheMeterAtItsRaritysRate() {
        LineBalanceMinigame common = fight(Rarity.COMMON);
        LineBalanceMinigame ssr = fight(Rarity.SSR);
        common.update(0.01, false);
        ssr.update(0.01, false);
        assertEquals(0.30 + 0.15 * 0.01, common.getProgress(), 1e-9);
        assertEquals(0.30 + 0.15 * 0.01, ssr.getProgress(), 1e-9);
    }

    @Test
    void keepingTheFishInTheBarLandsIt() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON, STAY_LOW);
        assertEquals(MinigameResult.CAUGHT, runFor(minigame, 15, false));
        assertEquals(1.0, minigame.getProgress());
    }

    @Test
    void anEmptyMeterDoesNotLoseTheFish() {
        FishBehavior swimToTop = new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 1.0;
            }
        };
        LineBalanceMinigame minigame = fight(Rarity.COMMON, swimToTop);
        assertEquals(MinigameResult.IN_PROGRESS, runFor(minigame, 5, false));
        assertEquals(0.0, minigame.getProgress());
        assertTrue(minigame.getTimeLeft() > 0);
    }

    @Test
    void runningOutOfTimeLosesTheFish() {
        FishBehavior swimToTop = new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 1.0;
            }
        };
        LineBalanceMinigame minigame = fight(Rarity.COMMON, swimToTop);
        assertEquals(MinigameResult.ESCAPED, runFor(minigame, LineBalanceMinigame.FIGHT_SECONDS + 1, false));
        assertEquals(0.0, minigame.getProgress());
    }

    @Test
    void reelingRaisesTheBarButNeverPastTheTop() {
        LineBalanceMinigame minigame = fight(Rarity.RARE);
        double start = minigame.getBarPosition();
        minigame.update(0.1, true);
        assertTrue(minigame.getBarPosition() > start);
        runFor(minigame, 3, true);
        assertTrue(minigame.getBarPosition() <= 1 - minigame.getBarSize() / 2 + 1e-9);
    }

    @Test
    void barStaysOnTheTrackWhateverThePlayerDoes() {
        LineBalanceMinigame minigame = fight(Rarity.SSR, new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 0;
            }
        });
        Random input = new Random(7);
        double half = minigame.getBarSize() / 2;
        for (int i = 0; i < 1000; i++) {
            minigame.update(DT, input.nextBoolean());
            assertTrue(minigame.getBarPosition() >= half - 1e-9);
            assertTrue(minigame.getBarPosition() <= 1 - half + 1e-9);
        }
    }

    @Test
    void finishedFightDoesNotChange() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON, new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 1.0;
            }
        });
        runFor(minigame, LineBalanceMinigame.FIGHT_SECONDS + 1, false);
        double bar = minigame.getBarPosition();
        assertEquals(MinigameResult.ESCAPED, minigame.update(DT, true));
        assertEquals(bar, minigame.getBarPosition());
    }

    @Test
    void reportsHowFarTheFishMoved() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON, new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 0.2;
            }
        });
        minigame.update(DT, false);
        assertEquals(0.2, minigame.getLastFishMove(), 1e-9);
    }

    @Test
    void timeLeftCountsDown() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON);
        minigame.update(1.0, false);
        assertEquals(LineBalanceMinigame.FIGHT_SECONDS - 1.0, minigame.getTimeLeft(), 1e-9);
    }

    @Test
    void shockIsAvailableAsSoonAsTheFightStarts() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON);
        assertTrue(minigame.canShock());
        assertEquals(0, minigame.getShockCooldown(), 1e-9);
    }

    @Test
    void shockBoostsTheMeterAndThenCoolsDown() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON, STAY_LOW);
        assertTrue(minigame.canShock());
        assertTrue(minigame.shock());
        assertEquals(LineBalanceMinigame.START_PROGRESS + LineBalanceMinigame.SHOCK_BOOST,
                minigame.getProgress(), 1e-9);
        assertEquals(LineBalanceMinigame.SHOCK_COOLDOWN_SECONDS, minigame.getShockCooldown(), 1e-9);
        assertFalse(minigame.shock(), "the shock should be on cooldown");

        for (double t = 0; t < LineBalanceMinigame.SHOCK_COOLDOWN_SECONDS + 0.1; t += DT) {
            minigame.update(DT, false);
        }
        assertTrue(minigame.canShock());
        assertTrue(minigame.shock());
    }

    @Test
    void shockingOutsideTheBarIsWastedAndStartsTheCooldown() {
        FishBehavior swimToTop = new FishBehavior() {
            @Override
            public double move(double dt, double position) {
                return 1.0;
            }
        };
        LineBalanceMinigame minigame = fight(Rarity.COMMON, swimToTop);
        minigame.update(DT, false);
        assertFalse(minigame.isFishInBar());

        double before = minigame.getProgress();
        assertTrue(minigame.canShock(), "the shock is ready even when the fish is outside");
        assertTrue(minigame.shock());
        assertEquals(before, minigame.getProgress(), 1e-9, "a wasted shock gives no progress");
        assertEquals(LineBalanceMinigame.SHOCK_COOLDOWN_SECONDS, minigame.getShockCooldown(), 1e-9);
        assertFalse(minigame.shock(), "the wasted shock still uses up the shock");
    }

    @Test
    void appearanceBehavioursDriveOpacityAndClones() {
        TrickingBehavior tricking = new TrickingBehavior(2, 1.0, 1.0, new Random(1));
        HidingBehavior hiding = new HidingBehavior(1.0, 1.0);
        LineBalanceMinigame minigame = new LineBalanceMinigame(
                new TestFish("Ghost", Rarity.RARE), List.of(tricking, hiding));

        assertEquals(1.0, minigame.getFishOpacity(), 1e-9);
        assertFalse(minigame.getGhostClones().isEmpty());

        minigame.update(1.2, false);
        assertEquals(HidingBehavior.HIDDEN_OPACITY, minigame.getFishOpacity(), 1e-9);

        minigame.update(0.9, false);
        assertEquals(1.0, minigame.getFishOpacity(), 1e-9);
        assertFalse(minigame.getGhostClones().isEmpty());
    }
}
