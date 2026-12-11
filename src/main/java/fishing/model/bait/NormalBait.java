package fishing.model.bait;

/**
 * The free starting bait. It never runs out. Catches Common and Rare fish,
 * with a very small chance of a Super Rare.
 */
public class NormalBait extends Bait {
    /**
     * Creates a normal bait.
     */
    public NormalBait() {
        super("Normal Bait", new double[] {0.66, 0.33, 0.01, 0});
    }

    @Override
    public boolean isUnlimited() {
        return true;
    }
}
