package fishing.logic;

import fishing.TestFish;
import fishing.model.Rarity;
import fishing.model.behavior.FishBehavior;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LineBalanceMinigameTest {

    private static final double DT = 0.016;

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
        assertTrue(minigame.isFishInBar());
    }

    @Test
    void fishInsideTheBarFillsTheMeterAtItsRaritysRate() {
        LineBalanceMinigame common = fight(Rarity.COMMON);
        LineBalanceMinigame ssr = fight(Rarity.SSR);
        common.update(0.01, false);
        ssr.update(0.01, false);
        assertEquals(0.30 + 0.15 * 0.01, common.getProgress(), 1e-9);
        assertEquals(0.30 + 0.06 * 0.01, ssr.getProgress(), 1e-9);
    }

    @Test
    void keepingTheFishInTheBarLandsIt() {
        FishBehavior stayLow = (dt, position) -> 0.1 - position;
        LineBalanceMinigame minigame = fight(Rarity.COMMON, stayLow);
        assertEquals(MinigameResult.CAUGHT, runFor(minigame, 15, false));
        assertEquals(1.0, minigame.getProgress());
    }

    @Test
    void losingTheFishEmptiesTheMeter() {
        FishBehavior swimToTop = (dt, position) -> 1.0;
        LineBalanceMinigame minigame = fight(Rarity.COMMON, swimToTop);
        assertEquals(MinigameResult.ESCAPED, runFor(minigame, 5, false));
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
        LineBalanceMinigame minigame = fight(Rarity.SSR, (dt, position) -> 0);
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
        LineBalanceMinigame minigame = fight(Rarity.COMMON, (dt, position) -> 1.0);
        runFor(minigame, 5, false);
        double bar = minigame.getBarPosition();
        assertEquals(MinigameResult.ESCAPED, minigame.update(DT, true));
        assertEquals(bar, minigame.getBarPosition());
    }

    @Test
    void reportsHowFarTheFishMoved() {
        LineBalanceMinigame minigame = fight(Rarity.COMMON, (dt, position) -> 0.2);
        minigame.update(DT, false);
        assertEquals(0.2, minigame.getLastFishMove(), 1e-9);
    }
}
