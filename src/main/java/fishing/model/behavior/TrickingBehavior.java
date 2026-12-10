package fishing.model.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The fish creates ghostly clones of itself. Each clone bobs on its own and fades in and out
 * on its own cycle, so the real fish is the only one that stays steady and fully visible.
 */
public class TrickingBehavior extends FishBehavior implements FishAppearance {

    /** Opacity a clone reaches while it is fully shown. */
    public static final double CLONE_OPACITY = 0.75;

    private static final double FADE_SECONDS = 0.25;
    private static final double MIN_BOB_AMPLITUDE = 0.08;
    private static final double MAX_BOB_AMPLITUDE = 0.18;
    private static final double MIN_BOB_PERIOD = 1.4;
    private static final double MAX_BOB_PERIOD = 2.8;

    private final double uptimeSeconds;
    private final double downtimeSeconds;
    private final double fadeSeconds;
    private final List<Clone> clones;

    /**
     * @param cloneCount how many ghost copies to show
     * @param uptimeSeconds how long a clone stays up, including its fade in
     * @param downtimeSeconds how long a clone stays away, including its fade out
     * @param random source of randomness for each clone's own movement and timing
     */
    public TrickingBehavior(int cloneCount, double uptimeSeconds, double downtimeSeconds, Random random) {
        if (cloneCount < 0 || uptimeSeconds <= 0 || downtimeSeconds <= 0) {
            throw new IllegalArgumentException("Bad tricking settings");
        }
        this.uptimeSeconds = uptimeSeconds;
        this.downtimeSeconds = downtimeSeconds;
        this.fadeSeconds = Math.min(FADE_SECONDS, Math.min(uptimeSeconds / 2, downtimeSeconds / 2));

        List<Clone> built = new ArrayList<>();
        for (int i = 0; i < cloneCount; i++) {
            double amplitude = range(random, MIN_BOB_AMPLITUDE, MAX_BOB_AMPLITUDE);
            double period = range(random, MIN_BOB_PERIOD, MAX_BOB_PERIOD);
            double cycle = uptimeSeconds + downtimeSeconds;
            double elapsed = random.nextDouble() * cycle;
            built.add(new Clone(amplitude, period, elapsed));
        }
        this.clones = List.copyOf(built);
    }

    @Override
    public double move(double dt, double position) {
        if (dt < 0) {
            throw new IllegalArgumentException("dt cannot be negative");
        }
        for (Clone clone : clones) {
            clone.elapsed += dt;
        }
        return 0;
    }

    @Override
    public List<GhostClone> getGhostClones() {
        List<GhostClone> result = new ArrayList<>();
        for (Clone clone : clones) {
            double opacity = opacityFor(clone.elapsed);
            if (opacity <= 0) {
                continue;
            }
            result.add(new GhostClone(bobOffset(clone), opacity));
        }
        return List.copyOf(result);
    }

    private double opacityFor(double elapsed) {
        double cycle = uptimeSeconds + downtimeSeconds;
        double time = elapsed % cycle;
        if (time < fadeSeconds) {
            return CLONE_OPACITY * smoothStep(time / fadeSeconds);
        }
        if (time < uptimeSeconds - fadeSeconds) {
            return CLONE_OPACITY;
        }
        if (time < uptimeSeconds) {
            return CLONE_OPACITY * (1.0 - smoothStep((time - (uptimeSeconds - fadeSeconds)) / fadeSeconds));
        }
        return 0.0;
    }

    private static double bobOffset(Clone clone) {
        return clone.amplitude * Math.sin(2 * Math.PI * clone.elapsed / clone.period);
    }

    private static double smoothStep(double progress) {
        double t = Math.max(0.0, Math.min(1.0, progress));
        return t * t * (3.0 - 2.0 * t);
    }

    private static double range(Random random, double min, double max) {
        return min + random.nextDouble() * (max - min);
    }

    private static final class Clone {
        private final double amplitude;
        private final double period;
        private double elapsed;

        private Clone(double amplitude, double period, double elapsed) {
            this.amplitude = amplitude;
            this.period = period;
            this.elapsed = elapsed;
        }
    }
}
