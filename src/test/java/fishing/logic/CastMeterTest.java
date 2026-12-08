package fishing.logic;

import fishing.model.CastZone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CastMeterTest {

    private static final double HALF_SWEEP = CastMeter.SWEEP_SECONDS / 2;

    @Test
    void powerRisesFromZero() {
        CastMeter meter = new CastMeter();
        assertEquals(0, meter.getPower());
        meter.update(HALF_SWEEP / 2);
        assertEquals(0.5, meter.getPower(), 1e-9);
        assertEquals(CastZone.OPEN_WATER, meter.getZone());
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
        CastMeter meter = new CastMeter();
        meter.update(HALF_SWEEP * 0.95);
        assertEquals(CastZone.DEEP, meter.getZone());
        meter.reset();
        assertEquals(0, meter.getPower());
        assertEquals(CastZone.SHALLOW, meter.getZone());
    }

    @Test
    void negativeTimeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CastMeter().update(-0.1));
    }
}
