package fishing.model;

/**
 * Thrown when the player tries to spend more points than they have.
 */
public class NotEnoughPointsException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int needed;
    private final int available;

    /**
     * @param needed points the purchase costs
     * @param available points the player has
     */
    public NotEnoughPointsException(int needed, int available) {
        super("You need " + needed + " points but only have " + available + ".");
        this.needed = needed;
        this.available = available;
    }

    /** @return points the purchase costs */
    public int getNeeded() {
        return needed;
    }

    /** @return points the player had */
    public int getAvailable() {
        return available;
    }
}
