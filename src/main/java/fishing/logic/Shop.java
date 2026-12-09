package fishing.logic;

import fishing.model.NotEnoughPointsException;
import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.bait.BlueBait;
import fishing.model.bait.MegaBait;

import java.util.List;

/**
 * Sells items for points. The shop works with any {@link Purchasable}, so new items only need
 * to be added to the stock list.
 */
public class Shop {

    private final List<Purchasable> stock;

    /**
     * @param stock the items for sale
     */
    public Shop(List<Purchasable> stock) {
        this.stock = List.copyOf(stock);
    }

    /**
     * Builds the game's shop. Add new items here.
     *
     * @return the shop with its normal stock
     */
    public static Shop createDefault() {
        return new Shop(List.of(new BlueBait(), new MegaBait()));
    }

    /** @return the items for sale; read-only */
    public List<Purchasable> getStock() {
        return stock;
    }

    /**
     * Buys items. If the player can't pay, nothing changes.
     *
     * @param player the buyer
     * @param item what to buy; must be in stock
     * @param quantity how many, at least 1
     * @throws NotEnoughPointsException if the player can't pay
     */
    public void buy(Player player, Purchasable item, int quantity) throws NotEnoughPointsException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (!stock.contains(item)) {
            throw new IllegalArgumentException(item.getName() + " is not sold here");
        }
        player.spend(item.getPrice() * quantity);
        item.deliverTo(player, quantity);
    }
}
