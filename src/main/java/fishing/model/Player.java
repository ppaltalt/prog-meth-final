package fishing.model;

import fishing.model.bait.Bait;
import fishing.model.bait.NormalBait;

/**
 * The player: their points, their bait and the bait on the hook.
 * Points can only change through {@link #earn(int)} and {@link #spend(int)}, so they can never go negative.
 */
public class Player {

    private int points;
    private final Inventory inventory = new Inventory();
    private Bait equippedBait = new NormalBait();

    /**
     * @param startingPoints points at the start of the game, 0 or more
     */
    public Player(int startingPoints) {
        if (startingPoints < 0) {
            throw new IllegalArgumentException("Starting points cannot be negative");
        }
        this.points = startingPoints;
    }

    /** @return the player's points */
    public int getPoints() {
        return points;
    }

    /**
     * Adds points.
     *
     * @param amount points to add, 0 or more
     */
    public void earn(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot earn a negative amount");
        }
        points += amount;
    }

    /**
     * Takes away points.
     *
     * @param amount points to spend, 0 or more
     * @throws NotEnoughPointsException if the player has fewer points than that; nothing changes then
     */
    public void spend(int amount) throws NotEnoughPointsException {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot spend a negative amount");
        }
        if (amount > points) {
            throw new NotEnoughPointsException(amount, points);
        }
        points -= amount;
    }

    /** @return the bait the player owns */
    public Inventory getInventory() {
        return inventory;
    }

    /** @return the bait on the hook */
    public Bait getEquippedBait() {
        return equippedBait;
    }

    /**
     * Puts a bait on the hook.
     *
     * @param bait the bait to use; limited bait must be in the inventory
     */
    public void equipBait(Bait bait) {
        if (!bait.isUnlimited() && inventory.getCount(bait) == 0) {
            throw new IllegalStateException("You don't have any " + bait.getName());
        }
        equippedBait = bait;
    }

    /**
     * Uses up one of the bait on the hook. When the last one is used, the hook goes back to NormalBait.
     */
    public void consumeEquippedBait() {
        if (equippedBait.isUnlimited()) {
            return;
        }
        inventory.remove(equippedBait);
        if (inventory.getCount(equippedBait) == 0) {
            equippedBait = new NormalBait();
        }
    }
}
