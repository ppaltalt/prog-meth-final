package fishing.model.behavior;

import java.util.ArrayList;

/**
 * The fish fades out, stays invisible for a while, then fades back in.
 * It doesn't move the fish, it only changes how see-through it is.
 */
public class HidingBehavior implements FishBehavior, FishAppearance {
    /** How long fading out or in takes, in seconds. */
    public static final double FADE_TIME = 0.25;

    private double visibleTime;
    private double hiddenTime;
    private double fadeTime;
    private double time;

    /**
     * Creates a hiding behaviour.
     *
     * @param visibleTime how long the fish stays visible each time, in seconds
     * @param hiddenTime how long the fish stays hidden each time, in seconds
     */
    public HidingBehavior(double visibleTime, double hiddenTime) {
        if (visibleTime <= 0 || hiddenTime <= 0) {
            throw new IllegalArgumentException("Visible and hidden times must be above 0");
        }
        this.visibleTime = visibleTime;
        this.hiddenTime = hiddenTime;
        fadeTime = FADE_TIME;
        if (fadeTime > visibleTime / 2) {
            fadeTime = visibleTime / 2;
        }
        if (fadeTime > hiddenTime / 2) {
            fadeTime = hiddenTime / 2;
        }
    }

    @Override
    public double move(double dt, double position) {
        time += dt;
        return 0;
    }

    @Override
    public double getOpacity() {
        double cycle = visibleTime + hiddenTime;
        double t = time % cycle;
        if (t < visibleTime - fadeTime) {
            return 1.0;
        }
        if (t < visibleTime) {
            return 1.0 - (t - (visibleTime - fadeTime)) / fadeTime;
        }
        if (t < cycle - fadeTime) {
            return 0.0;
        }
        return (t - (cycle - fadeTime)) / fadeTime;
    }

    @Override
    public ArrayList<GhostClone> getGhostClones() {
        return new ArrayList<>();
    }
}
