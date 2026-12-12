package fishing.model.bait;

import fishing.model.Player;
import fishing.model.Purchasable;

/**
 * Bait you buy in the shop for 1000 points. It always catches a Super Rare fish.
 */
public class MegaBait extends Bait implements Purchasable {
    /** How much one Mega Bait costs. */
    public static final int PRICE = 1000;

    /**
     * Creates a mega bait.
     */
    public MegaBait() {
        super("Mega Bait", new double[] {0, 0, 1, 0});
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
