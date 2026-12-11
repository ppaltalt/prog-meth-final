package fishing.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastMeterTest {
    private static final double DELTA = 0.000001;

    @Test
    void startsAtZero() {
        CastMeter meter = new CastMeter();
        assertEquals(0, meter.getPower(), DELTA);
        assertFalse(meter.isInBonusWindow());
    }

    @Test
    void goesUpThenBackDown() {
        CastMeter meter = new CastMeter();
        meter.update(0.3);
        assertEquals(0.5, meter.getPower(), DELTA);
        meter.update(0.3);
        assertEquals(1.0, meter.getPower(), DELTA);
        meter.update(0.3);
        assertEquals(0.5, meter.getPower(), DELTA);
        meter.update(0.3);
        assertEquals(0.0, meter.getPower(), DELTA);
    }

    @Test
    void bonusWindowIsNearTheTop() {
        CastMeter meter = new CastMeter();
        meter.update(0.3);
        assertFalse(meter.isInBonusWindow());
        meter.update(0.15);
        assertTrue(meter.isInBonusWindow());
        meter.update(0.14);
        assertFalse(meter.isInBonusWindow());
    }

    @Test
    void resetGoesBackToZero() {
        CastMeter meter = new CastMeter();
        meter.update(0.4);
        meter.reset();
        assertEquals(0, meter.getPower(), DELTA);
        meter.update(0.3);
        assertEquals(0.5, meter.getPower(), DELTA);
    }
}
