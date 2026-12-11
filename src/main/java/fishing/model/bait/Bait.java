package fishing.model.bait;

import fishing.model.Rarity;
import fishing.model.fish.Fish;

/**
 * Base class for all baits. Each bait has a table with the chance of each rarity
 * biting it (the chances add up to 1). The subclasses fill in the table and decide
 * if the bait is unlimited.
 */
public abstract class Bait {
    private String name;
    private double[] chances;

    /**
     * Only subclasses can call this, since a plain "Bait" doesn't make sense.
     *
     * @param name the bait's name
     * @param chances the chance of each rarity, in the order COMMON, RARE, SUPER_RARE, SSR
     */
    protected Bait(String name, double[] chances) {
        if (chances.length != Rarity.values().length) {
            throw new IllegalArgumentException("A bait needs one chance for each rarity");
        }
        double total = 0;
        for (int i = 0; i < chances.length; i++) {
            if (chances[i] < 0 || chances[i] > 1) {
                throw new IllegalArgumentException("A chance must be between 0 and 1");
            }
            total += chances[i];
        }
        if (Math.abs(total - 1.0) > 0.000001) {
            throw new IllegalArgumentException("The chances of a bait must add up to 1");
        }
        this.name = name;
        this.chances = chances;
    }

    /**
     * Gets the chance that a fish of this rarity bites this bait.
     *
     * @param rarity the rarity
     * @return the chance, from 0.0 to 1.0
     */
    public double getChance(Rarity rarity) {
        return chances[rarity.ordinal()];
    }

    /**
     * Checks if a fish can bite this bait. A fish can bite if its rarity has a chance above 0.
     *
     * @param fish the fish to check
     * @return true if the fish can bite this bait
     */
    public boolean canAttract(Fish fish) {
        return getChance(fish.getRarity()) > 0;
    }

    /**
     * Tells if this bait never runs out.
     *
     * @return true if the bait is unlimited
     */
    public abstract boolean isUnlimited();

    /**
     * Gets the bait's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
