package fishing.logic;

/**
 * The power meter you see while holding the left mouse button to cast. The power goes up
 * to 1.0, then back down to 0.0, and keeps going until the button is let go.
 * Near the top there is a small cast bonus window.
 */
public class CastMeter {
    /** How much power is added per second (going from 0 to 1 takes 0.6 seconds). */
    public static final double SPEED = 1.0 / 0.6;
    /** The lowest power inside the cast bonus window. */
    public static final double BONUS_START = 0.60;
    /** The highest power inside the cast bonus window. */
    public static final double BONUS_END = 0.95;

    private double power;
    private boolean goingUp;

    /**
     * Creates a meter starting at 0 power.
     */
    public CastMeter() {
        reset();
    }

    /**
     * Puts the meter back to 0 for a new cast.
     */
    public void reset() {
        power = 0;
        goingUp = true;
    }

    /**
     * Moves the power up or down. Turns around when it hits 0 or 1.
     *
     * @param dt time since the last frame in seconds
     */
    public void update(double dt) {
        if (goingUp) {
            power += SPEED * dt;
            if (power >= 1) {
                power = 1;
                goingUp = false;
            }
        } else {
            power -= SPEED * dt;
            if (power <= 0) {
                power = 0;
                goingUp = true;
            }
        }
    }

    /**
     * Gets the current power.
     *
     * @return the power from 0.0 to 1.0
     */
    public double getPower() {
        return power;
    }

    /**
     * Checks if the power is inside the cast bonus window right now.
     *
     * @return true if letting go now would hit the cast bonus
     */
    public boolean isInBonusWindow() {
        return power >= BONUS_START && power <= BONUS_END;
    }
}
