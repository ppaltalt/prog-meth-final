package fishing.model.behavior;

/**
 * The fish fades out, stays invisible for a while, then fades back in. The fades are tweened
 * over {@link #FADE_SECONDS} instead of the opacity snapping between visible and hidden, and the
 * fish is completely invisible while it is hidden.
 */
public class HidingBehavior extends FishBehavior implements FishAppearance {

    /** Opacity while the fish is hidden. */
    public static final double HIDDEN_OPACITY = 0.0;

    /** How long the fade out and the fade back in take, in seconds. */
    public static final double FADE_SECONDS = 0.25;

    private final double visibleSeconds;
    private final double hiddenSeconds;
    private final double fadeSeconds;
    private double elapsed;

    /**
     * @param visibleSeconds how long the fish stays visible each cycle
     * @param hiddenSeconds how long the fish stays hidden each cycle
     */
    public HidingBehavior(double visibleSeconds, double hiddenSeconds) {
        if (visibleSeconds <= 0 || hiddenSeconds <= 0) {
            throw new IllegalArgumentException("Bad hiding settings");
        }
        this.visibleSeconds = visibleSeconds;
        this.hiddenSeconds = hiddenSeconds;
        this.fadeSeconds = Math.min(FADE_SECONDS, Math.min(visibleSeconds / 2, hiddenSeconds / 2));
    }

    @Override
    public double move(double dt, double position) {
        if (dt < 0) {
            throw new IllegalArgumentException("dt cannot be negative");
        }
        elapsed += dt;
        return 0;
    }

    @Override
    public double getOpacity() {
        double cycle = visibleSeconds + hiddenSeconds;
        double time = elapsed % cycle;
        if (time < visibleSeconds - fadeSeconds) {
            return 1.0;
        }
        if (time < visibleSeconds) {
            return 1.0 - smoothStep((time - (visibleSeconds - fadeSeconds)) / fadeSeconds);
        }
        double fadeInStart = cycle - fadeSeconds;
        if (time < fadeInStart) {
            return HIDDEN_OPACITY;
        }
        return smoothStep((time - fadeInStart) / fadeSeconds);
    }

    private static double smoothStep(double progress) {
        double t = Math.max(0.0, Math.min(1.0, progress));
        return t * t * (3.0 - 2.0 * t);
    }

}
