package fishing.logic;

import fishing.model.fish.AbyssLeviathan;
import fishing.model.fish.Bluegill;
import fishing.model.fish.Carp;
import fishing.model.fish.Catfish;
import fishing.model.fish.Eel;
import fishing.model.fish.Fish;
import fishing.model.fish.GoldenKoi;
import fishing.model.fish.Moonfish;
import fishing.model.fish.Pike;
import fishing.model.fish.SuperBaitCatch;
import fishing.model.fish.Trout;

import java.util.List;

/**
 * Every fish species in the game.
 */
public class FishCatalog {

    private final List<Fish> allFish;

    /**
     * @param fish the species in the game, at least one
     */
    public FishCatalog(List<Fish> fish) {
        if (fish.isEmpty()) {
            throw new IllegalArgumentException("The catalog needs at least one fish");
        }
        this.allFish = List.copyOf(fish);
    }

    /**
     * Builds the game's catalog. Add each new fish class here.
     *
     * @return the catalog with every species
     */
    public static FishCatalog createDefault() {
        return new FishCatalog(List.of(
                // Common
                new Carp(), new Bluegill(), new Catfish(),
                // Rare
                new Trout(), new Eel(),
                // Super Rare
                new Pike(), new Moonfish(),
                // SSR
                new GoldenKoi(), new AbyssLeviathan(),
                // Special catches (not in the collection)
                new SuperBaitCatch()
                // TODO: add the rest of the 30 fish here
        ));
    }

    /** @return every species, including special catches; read-only */
    public List<Fish> getAllFish() {
        return allFish;
    }

    /** @return only the species that count toward the collection; read-only */
    public List<Fish> getCollectibleFish() {
        return allFish.stream().filter(Fish::isCollectible).toList();
    }

    /** @return how many species count toward the collection */
    public int getCollectibleCount() {
        return getCollectibleFish().size();
    }
}
