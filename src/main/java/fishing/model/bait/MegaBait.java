package fishing.model.bait;

import fishing.model.Player;
import fishing.model.Purchasable;

/**
 * Bait you buy in the shop for 500 points. It always catches a Super Rare fish.
 */
public class MegaBait extends Bait implements Purchasable {
    /** How much one Mega Bait costs. */
    public static final int PRICE = 0;

    /**
     * Creates a mega bait.
     */
    public MegaBait() {
        super("Mega Bait", new double[] {0.01, 0.33, 0.33, 0.33});
    }

    @Override
    public boolean isUnlimited() {
        return false;
    }

    @Override
    public int getPrice() {
        return PRICE;
    }

    @Override
    public void giveTo(Player player, int amount) {
        player.getInventory().addBait(this, amount);
    }
}
