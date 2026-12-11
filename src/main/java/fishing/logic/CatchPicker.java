package fishing.logic;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.Bait;
import fishing.model.fish.Fish;

import java.util.ArrayList;
import java.util.Random;

/**
 * Chooses which fish takes the bait. This happens in two steps:
 * first a rarity is picked using the bait's rarity table, then one fish of that rarity
 * is picked from the fish that bite in this time period. If a rarity has no fish in this
 * time period it is skipped, and the other chances are scaled up so they still add up to 1.
 */
public class CatchPicker {
    private FishCatalog catalog;
    private Random random;

    /**
     * Creates a catch picker.
     *
     * @param catalog all the fish in the game
     * @param random random number generator
     */
    public CatchPicker(FishCatalog catalog, Random random) {
        this.catalog = catalog;
        this.random = random;
    }

    /**
     * Picks the fish that takes the bait.
     *
     * @param bait the bait on the hook
     * @param time the time period
     * @return the fish, or null if no fish can bite right now
     */
    public Fish pickFish(Bait bait, TimeOfDay time) {
        Rarity rarity = pickRarity(bait, time);
        if (rarity == null) {
            return null;
        }
        ArrayList<Fish> options = getPossibleFish(bait, time, rarity);
        return options.get(random.nextInt(options.size()));
    }

    /**
     * Gets the chance that a rarity is picked, after skipping rarities that have no fish right now.
     *
     * @param rarity the rarity to check
     * @param bait the bait on the hook
     * @param time the time period
     * @return the chance from 0.0 to 1.0, or 0 if no fish of that rarity can bite
     */
    public double getChance(Rarity rarity, Bait bait, TimeOfDay time) {
        double total = getTotalWeight(bait, time);
        if (total == 0) {
            return 0;
        }
        return getWeight(rarity, bait, time) / total;
    }

    /**
     * Gets all the fish of one rarity that bite in this time period and can bite this bait.
     *
     * @param bait the bait on the hook
     * @param time the time period
     * @param rarity the rarity
     * @return the matching fish (can be empty)
     */
    public ArrayList<Fish> getPossibleFish(Bait bait, TimeOfDay time, Rarity rarity) {
        ArrayList<Fish> result = new ArrayList<>();
        for (Fish fish : catalog.getAllFish()) {
            if (fish.getRarity() == rarity && fish.isActiveAt(time) && bait.canAttract(fish)) {
                result.add(fish);
            }
        }
        return result;
    }

    private double getWeight(Rarity rarity, Bait bait, TimeOfDay time) {
        if (getPossibleFish(bait, time, rarity).isEmpty()) {
            return 0;
        }
        return bait.getChance(rarity);
    }

    private double getTotalWeight(Bait bait, TimeOfDay time) {
        double total = 0;
        for (Rarity rarity : Rarity.values()) {
            total += getWeight(rarity, bait, time);
        }
        return total;
    }

    private Rarity pickRarity(Bait bait, TimeOfDay time) {
        double total = getTotalWeight(bait, time);
        if (total == 0) {
            return null;
        }
        double roll = random.nextDouble() * total;
        Rarity last = null;
        for (Rarity rarity : Rarity.values()) {
            double weight = getWeight(rarity, bait, time);
            if (weight > 0) {
                last = rarity;
                if (roll < weight) {
                    return rarity;
                }
                roll -= weight;
            }
        }
        return last;
    }
}
