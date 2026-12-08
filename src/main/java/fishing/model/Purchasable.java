package fishing.model;

/**
 * Something the shop can sell. The shop only talks to this interface, so a new kind of item
 * (a new bait, a rod, a hat) can be sold without changing the shop's code.
 */
public interface Purchasable {

    /** @return the name shown in the shop */
    String getName();

    /** @return the price of one item, in points */
    int getPrice();

    /**
     * Gives the bought items to the player. The shop calls this after the player has paid.
     *
     * @param player the buyer
     * @param quantity how many were bought, at least 1
     */
    void deliverTo(Player player, int quantity);
}
