package fishing.model.bait;

import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.Rarity;

import java.util.Map;

/**
 * Bought in the shop for 500 points. Always catches an SR fish.
 */
public class MegaBait extends Bait implements Purchasable {

    /** Price of one MegaBait, in points. */
    public static final int PRICE = 1000;

    /** Creates a mega bait. */
    public MegaBait() {
        super("Mega Bait", Map.of(Rarity.SUPER_RARE, 1.0));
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
