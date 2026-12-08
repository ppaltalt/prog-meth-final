package fishing.model.bait;

import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.Rarity;

/**
 * Bought in the shop. Catches Common, Rare and Super Rare fish, and can hook a "Super Bait".
 */
public class RareBait extends Bait implements Purchasable {

    /** Price of one RareBait, in points. */
    public static final int PRICE = 100;

    /** Creates a rare bait. */
    public RareBait() {
        super("Rare Bait", Rarity.COMMON, Rarity.RARE, Rarity.SUPER_RARE);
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
    public void deliverTo(Player player, int quantity) {
        player.getInventory().add(this, quantity);
    }
}
