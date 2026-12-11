package fishing.model.bait;

/**
 * The "Wormfish" bait. You can't buy it, you only get it by catching a Wormfish.
 * It catches Rare and Super Rare fish.
 */
public class WormBait extends Bait {
    /**
     * Creates a wormfish bait.
     */
    public WormBait() {
        super("Wormfish", new double[] {0, 0.8, 0.2, 0});
    }

    @Override
    public boolean isUnlimited() {
        return false;
    }
}
