package fishing.model.behavior;

/**
 * The fish floats up and down in a smooth wave (a sine wave). Every fish has this one.
 */
public class BobbingBehavior implements FishBehavior {
    private double height;
    private double period;
    private double time;

    /**
     * Creates a bobbing behaviour.
     *
     * @param height how far up and down the fish goes from the middle
     * @param period how many seconds one full wave takes
     */
    public BobbingBehavior(double height, double period) {
        if (height < 0 || period <= 0) {
            throw new IllegalArgumentException("Height can't be negative and period must be above 0");
        }
        this.height = height;
        this.period = period;
    }

    @Override
    public double move(double dt, double position) {
        double before = Math.sin(2 * Math.PI * time / period);
        time += dt;
        double after = Math.sin(2 * Math.PI * time / period);
        return height * (after - before);
    }
}
