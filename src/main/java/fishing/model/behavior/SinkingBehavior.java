package fishing.model.behavior;

import java.util.Random;

/**
 * The fish slowly sinks to the bottom, then quickly swims back up to a random height.
 */
public class SinkingBehavior implements FishBehavior {
    /** Positions at or below this count as the bottom. */
    public static final double BOTTOM = 0.05;
    /** How many times faster the fish rises than it sinks. */
    public static final double RISE_FACTOR = 6.0;

    private double sinkSpeed;
    private Random random;
    private boolean rising = false;
    private double riseTarget;

    /**
     * Creates a sinking behaviour.
     *
     * @param sinkSpeed how fast the fish sinks, in track units per second
     * @param random random number generator
     */
    public SinkingBehavior(double sinkSpeed, Random random) {
        if (sinkSpeed <= 0) {
            throw new IllegalArgumentException("Sink speed must be above 0");
        }
        this.sinkSpeed = sinkSpeed;
        this.random = random;
    }

    @Override
    public double move(double dt, double position) {
        if (rising) {
            double step = sinkSpeed * RISE_FACTOR * dt;
            double distance = riseTarget - position;
            if (distance <= step) {
                rising = false;
                if (distance < 0) {
                    return 0;
                }
                return distance;
            }
            return step;
        }
        if (position <= BOTTOM) {
            rising = true;
            riseTarget = 0.5 + 0.4 * random.nextDouble();
            return 0;
        }
        return -sinkSpeed * dt;
    }

    /**
     * Checks if the fish is swimming back up.
     *
     * @return true while rising
     */
    public boolean isRising() {
        return rising;
    }
}
