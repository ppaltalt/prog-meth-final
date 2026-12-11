package fishing.model.behavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * The fish makes clones of itself. Each clone bobs around the real fish and fades
 * in and out on its own timer. Clones are drawn with lower opacity than the real fish.
 */
public class TrickingBehavior implements FishBehavior, FishAppearance {
    /** The opacity of a clone when it is fully shown. */
    public static final double CLONE_OPACITY = 0.75;
    /** How long a clone takes to fade in or out, in seconds. */
    public static final double FADE_TIME = 0.25;

    private double upTime;
    private double downTime;
    private double fadeTime;
    private double[] heights;
    private double[] periods;
    private double[] times;

    /**
     * Creates a tricking behaviour.
     *
     * @param cloneCount how many clones to make
     * @param upTime how long a clone is shown each time, in seconds
     * @param downTime how long a clone is gone each time, in seconds
     * @param random random number generator, used to give each clone its own movement
     */
    public TrickingBehavior(int cloneCount, double upTime, double downTime, Random random) {
        if (cloneCount < 0 || upTime <= 0 || downTime <= 0) {
            throw new IllegalArgumentException("Invalid tricking values");
        }
        this.upTime = upTime;
        this.downTime = downTime;
        fadeTime = FADE_TIME;
        if (fadeTime > upTime / 2) {
            fadeTime = upTime / 2;
        }
        if (fadeTime > downTime / 2) {
            fadeTime = downTime / 2;
        }

        heights = new double[cloneCount];
        periods = new double[cloneCount];
        times = new double[cloneCount];
        for (int i = 0; i < cloneCount; i++) {
            heights[i] = 0.08 + random.nextDouble() * 0.10;
            periods[i] = 1.4 + random.nextDouble() * 1.4;
            times[i] = random.nextDouble() * (upTime + downTime);
        }
    }

    @Override
    public double move(double dt, double position) {
        for (int i = 0; i < times.length; i++) {
            times[i] += dt;
        }
        return 0;
    }

    @Override
    public double getOpacity() {
        return 1.0;
    }

    @Override
    public ArrayList<GhostClone> getGhostClones() {
        ArrayList<GhostClone> clones = new ArrayList<>();
        for (int i = 0; i < times.length; i++) {
            double opacity = getCloneOpacity(times[i]);
            if (opacity > 0) {
                double offset = heights[i] * Math.sin(2 * Math.PI * times[i] / periods[i]);
                clones.add(new GhostClone(offset, opacity));
            }
        }
        return clones;
    }

    /**
     * Gets how many clones this behaviour makes.
     *
     * @return the number of clones
     */
    public int getCloneCount() {
        return times.length;
    }

    private double getCloneOpacity(double time) {
        double t = time % (upTime + downTime);
        if (t < fadeTime) {
            return CLONE_OPACITY * t / fadeTime;
        }
        if (t < upTime - fadeTime) {
            return CLONE_OPACITY;
        }
        if (t < upTime) {
            return CLONE_OPACITY * (1.0 - (t - (upTime - fadeTime)) / fadeTime);
        }
        return 0.0;
    }
}
