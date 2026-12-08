package fishing.model.behavior;

import java.util.Random;

/**
 * Every so often the fish jumps suddenly up or down. Jumps lean toward the middle of the track
 * so the fish doesn't get stuck at an edge.
 */
public class JoltingBehavior implements FishBehavior {

    private final double strength;
    private final double minInterval;
    private final double maxInterval;
    private final Random random;
    private double timeUntilJolt;

    /**
     * @param strength how far one jolt moves the fish, in track units
     * @param minInterval fewest seconds between jolts
     * @param maxInterval most seconds between jolts
     * @param random source of randomness; pass a seeded one in tests
     */
    public JoltingBehavior(double strength, double minInterval, double maxInterval, Random random) {
        if (strength <= 0 || minInterval <= 0 || maxInterval < minInterval) {
            throw new IllegalArgumentException("Bad jolting settings");
        }
        this.strength = strength;
        this.minInterval = minInterval;
        this.maxInterval = maxInterval;
        this.random = random;
        this.timeUntilJolt = nextInterval();
    }

    @Override
    public double move(double dt, double position) {
        timeUntilJolt -= dt;
        if (timeUntilJolt > 0) {
            return 0;
        }
        timeUntilJolt = nextInterval();
        double chanceUp = position < 0.5 ? 0.7 : 0.3;
        return random.nextDouble() < chanceUp ? strength : -strength;
    }

    private double nextInterval() {
        return minInterval + random.nextDouble() * (maxInterval - minInterval);
    }
}
