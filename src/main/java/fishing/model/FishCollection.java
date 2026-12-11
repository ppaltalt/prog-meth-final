package fishing.model;

import fishing.model.fish.Fish;

import java.util.HashMap;

/**
 * Keeps track of which fish the player has caught and how many of each.
 */
public class FishCollection {
    private HashMap<String, Integer> caughtCounts = new HashMap<>();

    /**
     * Creates an empty collection.
     */
    public FishCollection() {
    }

    /**
     * Adds a caught fish to the collection.
     *
     * @param fish the fish that was caught
     * @return true if this is the first time this kind of fish was caught
     */
    public boolean addCatch(Fish fish) {
        int count = getCatchCount(fish);
        caughtCounts.put(fish.getName(), count + 1);
        return count == 0;
    }

    /**
     * Checks if the player has caught this fish before.
     *
     * @param fish the fish to check
     * @return true if it was caught at least once
     */
    public boolean hasCaught(Fish fish) {
        return getCatchCount(fish) > 0;
    }

    /**
     * Gets how many of this fish the player has caught.
     *
     * @param fish the fish to check
     * @return the number caught, 0 if never
     */
    public int getCatchCount(Fish fish) {
        if (caughtCounts.containsKey(fish.getName())) {
            return caughtCounts.get(fish.getName());
        }
        return 0;
    }

    /**
     * Gets how many different kinds of fish have been caught.
     *
     * @return the number of species caught
     */
    public int getSpeciesCaught() {
        return caughtCounts.size();
    }
}
