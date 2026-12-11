package fishing.logic;

import fishing.model.NotEnoughPointsException;
import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.bait.BlueBait;
import fishing.model.bait.MegaBait;

import java.util.ArrayList;

/**
 * The shop where the player spends points on bait. It can sell anything that implements Purchasable.
 */
public class Shop {
    private ArrayList<Purchasable> items = new ArrayList<>();

    /**
     * Creates the shop. It sells Blue Bait and Mega Bait.
     */
    public Shop() {
        items.add(new BlueBait());
        items.add(new MegaBait());
    }

    /**
     * Gets the items for sale.
     *
     * @return the list of items
     */
    public ArrayList<Purchasable> getItems() {
        return items;
    }

    /**
     * Buys an item. The points are taken first, so if the player can't pay they get nothing.
     *
     * @param player the player buying
     * @param item the item to buy
     * @param amount how many to buy
     * @throws NotEnoughPointsException if the player doesn't have enough points
     */
    public void buy(Player player, Purchasable item, int amount) throws NotEnoughPointsException {
        if (amount < 1) {
            throw new IllegalArgumentException("Amount must be at least 1");
        }
        player.spendPoints(item.getPrice() * amount);
        item.giveTo(player, amount);
    }
}
