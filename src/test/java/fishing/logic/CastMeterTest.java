package fishing.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastMeterTest {

    private static final double HALF_SWEEP = CastMeter.SWEEP_SECONDS / 2;

    private static CastMeter atPower(double power) {
        CastMeter meter = new CastMeter();
        meter.update(power * HALF_SWEEP);
        return meter;
    }

    @Test
    void powerRisesFromZero() {
        CastMeter meter = new CastMeter();
        assertEquals(0, meter.getPower());
        meter.update(HALF_SWEEP / 2);
        assertEquals(0.5, meter.getPower(), 1e-9);
    }

    @Test
    void powerBouncesOffTheTop() {
        CastMeter meter = new CastMeter();
        meter.update(HALF_SWEEP * 1.5);
        assertEquals(0.5, meter.getPower(), 1e-9);
        meter.update(HALF_SWEEP * 0.25);
        assertEquals(0.25, meter.getPower(), 1e-9);
    }

    @Test
    void aLongFrameCanCoverSeveralSweeps() {
        CastMeter meter = new CastMeter();
        meter.update(CastMeter.SWEEP_SECONDS * 2);
        assertEquals(0, meter.getPower(), 1e-9);
    }

    @Test
    void resetStartsAgainFromZero() {
        CastMeter meter = atPower(0.9);
        meter.reset();
        assertEquals(0, meter.getPower());
    }

    @Test
    void bonusWindowIsEasyEnoughToHit() {
        assertTrue(CastMeter.BONUS_WINDOW_END - CastMeter.BONUS_WINDOW_START >= 0.30,
                "the bonus window should be wide enough for an average player");

        assertFalse(atPower(CastMeter.BONUS_WINDOW_START - 0.01).isInBonusWindow());
        assertTrue(atPower(CastMeter.BONUS_WINDOW_START).isInBonusWindow());
        assertTrue(atPower((CastMeter.BONUS_WINDOW_START + CastMeter.BONUS_WINDOW_END) / 2)
                .isInBonusWindow());
        assertTrue(atPower(CastMeter.BONUS_WINDOW_END).isInBonusWindow());
        assertFalse(atPower(CastMeter.BONUS_WINDOW_END + 0.01).isInBonusWindow());
    }

    @Test
    void negativeTimeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CastMeter().update(-0.1));
    }
}
