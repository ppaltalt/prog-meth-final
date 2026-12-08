package fishing.model.behavior;

/**
 * Smooth up-and-down wave. Every fish should have one so it never sits still.
 */
public class BobbingBehavior implements FishBehavior {

    private final double amplitude;
    private final double periodSeconds;
    private double elapsed;

    /**
     * @param amplitude how far above and below its centre the fish swings, in track units (0.0 to 1.0)
     * @param periodSeconds seconds for one full up-and-down swing
     */
    public BobbingBehavior(double amplitude, double periodSeconds) {
        if (amplitude < 0 || periodSeconds <= 0) {
            throw new IllegalArgumentException("Amplitude must be 0 or more and period above 0");
        }
        this.amplitude = amplitude;
        this.periodSeconds = periodSeconds;
    }

    @Override
    public double move(double dt, double position) {
        double before = Math.sin(2 * Math.PI * elapsed / periodSeconds);
        elapsed += dt;
        double after = Math.sin(2 * Math.PI * elapsed / periodSeconds);
        return amplitude * (after - before);
    }
}
