package fishing.model.bait;

/**
 * The "Gold Wormfish" bait. You can't buy it, you only get it by catching a Gold Wormfish.
 * It catches Rare, Super Rare and SSR fish.
 */
public class GoldWormBait extends Bait {
    /**
     * Creates a gold wormfish bait.
     */
    public GoldWormBait() {
        super("Gold Wormfish", new double[] {0, 0.6, 0.3, 0.1});
    }

    @Override
    public boolean isUnlimited() {
        return false;
    }
}
