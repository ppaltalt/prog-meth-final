package fishing.model.behavior;

import java.util.Random;

/**
 * The fish rests, then sprints to the far end of the track, then rests again.
 */
public class DartingBehavior implements FishBehavior {

    private static final double NOT_DARTING = -1;

    private final double speed;
    private final double restSeconds;
    private final Random random;
    private double restLeft;
    private double target = NOT_DARTING;

    /**
     * @param speed track units per second while sprinting
     * @param restSeconds average seconds of rest between sprints
     * @param random source of randomness; pass a seeded one in tests
     */
    public DartingBehavior(double speed, double restSeconds, Random random) {
        if (speed <= 0 || restSeconds < 0) {
            throw new IllegalArgumentException("Bad darting settings");
        }
        this.speed = speed;
        this.restSeconds = restSeconds;
        this.random = random;
        this.restLeft = restSeconds;
    }

    @Override
    public double move(double dt, double position) {
        if (target == NOT_DARTING) {
            restLeft -= dt;
            if (restLeft > 0) {
                return 0;
            }
            target = position < 0.5 ? 0.9 + 0.1 * random.nextDouble() : 0.1 * random.nextDouble();
        }
        double distance = target - position;
        double step = speed * dt;
        if (Math.abs(distance) <= step) {
            target = NOT_DARTING;
            restLeft = restSeconds * (0.5 + random.nextDouble());
            return distance;
        }
        return Math.signum(distance) * step;
    }
}
