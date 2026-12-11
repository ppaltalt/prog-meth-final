package fishing.model.behavior;

/**
 * One fake copy of a fish that TrickingBehavior draws in the minigame.
 */
public class GhostClone {
    private double offset;
    private double opacity;

    /**
     * Creates a clone.
     *
     * @param offset how far above (positive) or below (negative) the real fish the clone is
     * @param opacity how see-through the clone is, 0.0 to 1.0
     */
    public GhostClone(double offset, double opacity) {
        this.offset = offset;
        this.opacity = opacity;
    }

    /**
     * Gets how far the clone is from the real fish.
     *
     * @return the offset on the track
     */
    public double getOffset() {
        return offset;
    }

    /**
     * Gets how see-through the clone is.
     *
     * @return the opacity, 0.0 to 1.0
     */
    public double getOpacity() {
        return opacity;
    }
}
