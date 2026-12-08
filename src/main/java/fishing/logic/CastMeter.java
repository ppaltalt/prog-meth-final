package fishing.logic;

import fishing.model.CastZone;

/**
 * The power meter shown while SPACE is held. The power sweeps from 0.0 up to 1.0 and back down,
 * over and over, until the player lets go.
 */
public class CastMeter {

    /** Seconds for one full sweep, 0.0 up to 1.0 and back to 0.0. */
    public static final double SWEEP_SECONDS = 1.2;

    private double power;
    private boolean rising = true;

    /** Starts a new cast from 0 power. */
    public void reset() {
        power = 0;
        rising = true;
    }

    /**
     * Moves the meter.
     *
     * @param dt seconds since the last frame
     */
    public void update(double dt) {
        if (dt < 0) {
            throw new IllegalArgumentException("dt cannot be negative");
        }
        double step = 2.0 * dt / SWEEP_SECONDS;
        while (step > 0) {
            if (rising) {
                double room = 1.0 - power;
                if (step < room) {
                    power += step;
                    step = 0;
                } else {
                    power = 1.0;
                    step -= room;
                    rising = false;
                }
            } else {
                if (step < power) {
                    power -= step;
                    step = 0;
                } else {
                    step -= power;
                    power = 0.0;
                    rising = true;
                }
            }
        }
    }

    /** @return the current power, 0.0 to 1.0 */
    public double getPower() {
        return power;
    }

    /** @return the zone a cast would reach right now */
    public CastZone getZone() {
        return CastZone.fromPower(power);
    }
}
