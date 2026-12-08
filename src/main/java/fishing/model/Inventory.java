package fishing.model;

import fishing.model.bait.Bait;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The bait the player owns, and how many of each.
 * Two bait objects of the same class count as the same bait.
 */
public class Inventory {

    private final Map<Bait, Integer> baitCounts = new LinkedHashMap<>();

    /**
     * Adds bait.
     *
     * @param bait the bait to add
     * @param quantity how many, at least 1
     */
    public void add(Bait bait, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        baitCounts.merge(bait, quantity, Integer::sum);
    }

    /**
     * Removes one of a bait.
     *
     * @param bait the bait to remove
     * @return true if one was removed, false if there was none
     */
    public boolean remove(Bait bait) {
        int count = getCount(bait);
        if (count == 0) {
            return false;
        }
        if (count == 1) {
            baitCounts.remove(bait);
        } else {
            baitCounts.put(bait, count - 1);
        }
        return true;
    }

    /**
     * @param bait a bait
     * @return how many of it the player owns
     */
    public int getCount(Bait bait) {
        return baitCounts.getOrDefault(bait, 0);
    }

    /** @return every bait the player owns with its count; read-only */
    public Map<Bait, Integer> getAllBait() {
        return Collections.unmodifiableMap(baitCounts);
    }
}
