package fishing.model.bait;

import fishing.model.Rarity;
import fishing.model.fish.Fish;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * A bait the player can put on the hook. Each kind of bait has its own table of how likely
 * each rarity is to bite it.
 * <p>
 * Two bait objects of the same class are equal, so the inventory counts them together.
 */
public abstract class Bait {

    private final String name;
    private final Map<Rarity, Double> rarityChances;

    /**
     * @param name the name shown to the player
     * @param rarityChances the chance of each rarity biting; must add up to 1
     */
    protected Bait(String name, Map<Rarity, Double> rarityChances) {
        if (rarityChances.isEmpty()) {
            throw new IllegalArgumentException("A bait must attract at least one rarity");
        }
        double total = 0;
        for (double chance : rarityChances.values()) {
            if (chance < 0 || chance > 1) {
                throw new IllegalArgumentException("A rarity chance must be between 0 and 1");
            }
            total += chance;
        }
        if (Math.abs(total - 1.0) > 1e-9) {
            throw new IllegalArgumentException("The rarity chances of a bait must add up to 1");
        }
        this.name = name;
        this.rarityChances = Collections.unmodifiableMap(new EnumMap<>(rarityChances));
    }

    /** @return the name shown to the player */
    public String getName() {
        return name;
    }

    /**
     * @param rarity a rarity
     * @return the chance, 0.0 to 1.0, that this bait attracts that rarity
     */
    public double getChance(Rarity rarity) {
        return rarityChances.getOrDefault(rarity, 0.0);
    }

    /** @return every rarity this bait can attract with its chance; read-only */
    public Map<Rarity, Double> getRarityChances() {
        return rarityChances;
    }

    /**
     * Checks whether a fish can bite this bait. Subclasses may add rules on top of the rarity check.
     *
     * @param fish a fish
     * @return true if the fish can bite
     */
    public boolean canAttract(Fish fish) {
        return getChance(fish.getRarity()) > 0;
    }

    /** @return true if this bait never runs out */
    public abstract boolean isUnlimited();

    @Override
    public boolean equals(Object other) {
        return other != null && getClass() == other.getClass();
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
