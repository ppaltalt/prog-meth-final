package fishing.model.bait;

import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.Rarity;

import java.util.Map;

/**
 * Bought in the shop. Currently free to buy. Always catches a Rare fish.
 */
public class BlueBait extends Bait implements Purchasable {

    /** Price of one BlueBait, in points. */
    public static final int PRICE = 100;

    /** Creates a blue bait. */
    public BlueBait() {
        super("Blue Bait", Map.of(Rarity.RARE, 1.0));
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
