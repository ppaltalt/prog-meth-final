package fishing.logic;

/**
 * The power meter shown while the player holds the left mouse button. The power sweeps from
 * 0.0 up to 1.0 and back down, over and over, until the button is released.
 * <p>
 * Near the top of the sweep there is a cast-bonus window. Releasing inside it doubles the
 * reward of the next fish that is caught.
 */
public class CastMeter {

    /** Seconds for one full sweep, 0.0 up to 1.0 and back to 0.0. */
    public static final double SWEEP_SECONDS = 1.2;

    /** Lowest power inside the cast-bonus window. */
    public static final double BONUS_WINDOW_START = 0.60;
    /** Highest power inside the cast-bonus window. */
    public static final double BONUS_WINDOW_END = 0.95;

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

    /** @return true if the meter is inside the cast-bonus window */
    public boolean isInBonusWindow() {
        return power >= BONUS_WINDOW_START && power <= BONUS_WINDOW_END;
    }
}
