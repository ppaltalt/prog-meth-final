package fishing.model;

/**
 * Anything that can be sold in the shop. The shop only uses these methods,
 * so we can add new items later without changing the Shop class.
 */
public interface Purchasable {
    /**
     * Gets the item's name for the shop list.
     *
     * @return the name
     */
    String getName();

    /**
     * Gets the price of one item.
     *
     * @return the price in points
     */
    int getPrice();

    /**
     * Gives the item to the player after they paid for it.
     *
     * @param player the player who bought it
     * @param amount how many were bought
     */
    void giveTo(Player player, int amount);
}
