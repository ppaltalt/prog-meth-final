package fishing.model.bait;

import fishing.model.Rarity;
import fishing.model.fish.Fish;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * A bait the player can put on the hook. Each kind of bait decides which rarities can bite it.
 * <p>
 * Two bait objects of the same class are equal, so the inventory counts them together.
 */
public abstract class Bait {

    private final String name;
    private final Set<Rarity> attractedRarities;

    /**
     * @param name the name shown to the player
     * @param attractedRarities the rarities that can bite this bait
     */
    protected Bait(String name, Rarity... attractedRarities) {
        if (attractedRarities.length == 0) {
            throw new IllegalArgumentException("A bait must attract at least one rarity");
        }
        this.name = name;
        this.attractedRarities = EnumSet.copyOf(Arrays.asList(attractedRarities));
    }

    /** @return the name shown to the player */
    public String getName() {
        return name;
    }

    /** @return the rarities that can bite this bait; read-only */
    public Set<Rarity> getAttractedRarities() {
        return Collections.unmodifiableSet(attractedRarities);
    }

    /**
     * Checks whether a fish can bite this bait. Subclasses may add rules on top of the rarity check.
     *
     * @param fish a fish
     * @return true if the fish can bite
     */
    public boolean canAttract(Fish fish) {
        return attractedRarities.contains(fish.getRarity());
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
