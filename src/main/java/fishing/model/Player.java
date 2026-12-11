package fishing.model;

import fishing.model.bait.Bait;
import fishing.model.bait.NormalBait;

/**
 * The player. Has points, an inventory of bait, and the bait currently on the hook.
 */
public class Player {
    private int points;
    private Inventory inventory;
    private Bait equippedBait;

    /**
     * Creates a player with some starting points and normal bait on the hook.
     *
     * @param startingPoints points to start with (can't be negative)
     */
    public Player(int startingPoints) {
        if (startingPoints < 0) {
            throw new IllegalArgumentException("Starting points can't be negative");
        }
        points = startingPoints;
        inventory = new Inventory();
        equippedBait = new NormalBait();
    }

    /**
     * Adds points, for example after catching a fish.
     *
     * @param amount points to add
     */
    public void addPoints(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Can't add negative points");
        }
        points += amount;
    }

    /**
     * Spends points in the shop. If the player doesn't have enough, nothing changes.
     *
     * @param amount points to spend
     * @throws NotEnoughPointsException if the player has fewer points than amount
     */
    public void spendPoints(int amount) throws NotEnoughPointsException {
        if (amount < 0) {
            throw new IllegalArgumentException("Can't spend negative points");
        }
        if (amount > points) {
            throw new NotEnoughPointsException(amount, points);
        }
        points -= amount;
    }

    /**
     * Puts a bait on the hook. The player has to own it unless it's unlimited.
     *
     * @param bait the bait to use
     */
    public void equipBait(Bait bait) {
        if (!bait.isUnlimited() && inventory.getCount(bait) == 0) {
            throw new IllegalStateException("You don't have any " + bait.getName());
        }
        equippedBait = bait;
    }

    /**
     * Uses up one of the equipped bait. If it runs out the hook goes back to normal bait.
     */
    public void useEquippedBait() {
        if (equippedBait.isUnlimited()) {
            return;
        }
        inventory.removeBait(equippedBait);
        if (inventory.getCount(equippedBait) == 0) {
            equippedBait = new NormalBait();
        }
    }

    /**
     * Gets the player's points.
     *
     * @return the points
     */
    public int getPoints() {
        return points;
    }

    /**
     * Gets the player's bait inventory.
     *
     * @return the inventory
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Gets the bait that is on the hook right now.
     *
     * @return the equipped bait
     */
    public Bait getEquippedBait() {
        return equippedBait;
    }
}
