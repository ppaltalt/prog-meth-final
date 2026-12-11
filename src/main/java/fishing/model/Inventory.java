package fishing.model;

import fishing.model.bait.Bait;

import java.util.HashMap;

/**
 * Stores how many of each bait the player has. Baits are stored by their name,
 * so two BlueBait objects count as the same bait.
 */
public class Inventory {
    private HashMap<String, Integer> baitCounts = new HashMap<>();

    /**
     * Creates an empty inventory.
     */
    public Inventory() {
    }

    /**
     * Adds some bait to the inventory.
     *
     * @param bait the bait to add
     * @param amount how many to add, must be at least 1
     */
    public void addBait(Bait bait, int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Amount must be at least 1");
        }
        baitCounts.put(bait.getName(), getCount(bait) + amount);
    }

    /**
     * Takes one bait out of the inventory.
     *
     * @param bait the bait to remove
     * @return true if it worked, false if there was none left
     */
    public boolean removeBait(Bait bait) {
        int count = getCount(bait);
        if (count == 0) {
            return false;
        }
        baitCounts.put(bait.getName(), count - 1);
        return true;
    }

    /**
     * Gets how many of a bait the player has.
     *
     * @param bait the bait to check
     * @return the amount, 0 if none
     */
    public int getCount(Bait bait) {
        if (baitCounts.containsKey(bait.getName())) {
            return baitCounts.get(bait.getName());
        }
        return 0;
    }
}
