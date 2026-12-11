package fishing.model;

/**
 * Thrown when the player tries to buy something they can't afford.
 */
public class NotEnoughPointsException extends Exception {
    /**
     * Creates the exception with a message saying how many points were missing.
     *
     * @param price how much the item costs
     * @param points how many points the player has
     */
    public NotEnoughPointsException(int price, int points) {
        super("Not enough points! You need " + price + " but you have " + points + ".");
    }
}
