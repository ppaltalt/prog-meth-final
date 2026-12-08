package fishing.model.behavior;

import java.util.Random;

/**
 * The fish slowly sinks. When it reaches the bottom it swims quickly back up to a random height.
 */
public class SinkingBehavior implements FishBehavior {

    /** Positions at or below this count as the bottom. */
    public static final double BOTTOM = 0.05;
    private static final double RISE_SPEED_FACTOR = 6.0;

    private final double sinkSpeed;
    private final Random random;
    private double riseTarget = -1;

    /**
     * @param sinkSpeed track units per second while sinking
     * @param random source of randomness; pass a seeded one in tests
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
        if (riseTarget >= 0) {
            double step = sinkSpeed * RISE_SPEED_FACTOR * dt;
            double distance = riseTarget - position;
            if (distance <= step) {
                riseTarget = -1;
                return Math.max(distance, 0);
            }
            return step;
        }
        if (position <= BOTTOM) {
            riseTarget = 0.5 + 0.4 * random.nextDouble();
            return 0;
        }
        return -sinkSpeed * dt;
    }

    /** @return true while the fish is swimming back up */
    public boolean isRising() {
        return riseTarget >= 0;
    }
}
