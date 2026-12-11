package fishing.model.bait;

import fishing.model.Player;
import fishing.model.Purchasable;

/**
 * Bait you buy in the shop for 100 points. It always catches a Rare fish.
 */
public class BlueBait extends Bait implements Purchasable {
    /** How much one Blue Bait costs. */
    public static final int PRICE = 100;

    /**
     * Creates a blue bait.
     */
    public BlueBait() {
        super("Blue Bait", new double[] {0, 1, 0, 0});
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
