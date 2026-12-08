package fishing.model;

import fishing.model.fish.Fish;

import java.util.HashMap;
import java.util.Map;

/**
 * Which fish species the player has caught, and how many of each.
 */
public class FishCollection {

    private final Map<String, Integer> catchCounts = new HashMap<>();

    /**
     * Records a catch.
     *
     * @param fish the fish that was caught
     * @return true if this was the first of its species
     */
    public boolean record(Fish fish) {
        int before = getCatchCount(fish);
        catchCounts.put(fish.getName(), before + 1);
        return before == 0;
    }

    /**
     * @param fish a fish species
     * @return true if the player has caught at least one
     */
    public boolean hasCaught(Fish fish) {
        return getCatchCount(fish) > 0;
    }

    /**
     * @param fish a fish species
     * @return how many the player has caught
     */
    public int getCatchCount(Fish fish) {
        return catchCounts.getOrDefault(fish.getName(), 0);
    }

    /** @return how many different species the player has caught */
    public int getSpeciesCaught() {
        return catchCounts.size();
    }

    /**
     * @param totalSpecies how many species there are in the game
     * @return true if every species has been caught
     */
    public boolean isComplete(int totalSpecies) {
        return getSpeciesCaught() >= totalSpecies;
    }
}
