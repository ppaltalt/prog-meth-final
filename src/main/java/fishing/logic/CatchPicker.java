package fishing.logic;

import fishing.model.CastZone;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.Bait;
import fishing.model.fish.Fish;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Decides which fish bites, in two steps.
 * <ol>
 *   <li>Pick a rarity. The bait decides which rarities are allowed; each gets its base weight,
 *       multiplied by the cast zone. A rarity with no fish that can bite right now is skipped.</li>
 *   <li>Pick one fish of that rarity, evenly, from the fish that are active at this time of day
 *       and can bite this bait.</li>
 * </ol>
 */
public class CatchPicker {

    private final FishCatalog catalog;
    private final Random random;

    /**
     * @param catalog the fish in the game
     * @param random source of randomness; pass a seeded one in tests
     */
    public CatchPicker(FishCatalog catalog, Random random) {
        this.catalog = catalog;
        this.random = random;
    }

    /**
     * Works out the chance of each rarity biting.
     *
     * @param bait the bait on the hook
     * @param zone where the cast landed
     * @param time the time of day
     * @return each rarity that can bite with its chance, 0.0 to 1.0; the chances add up to 1.
     *         Empty if nothing can bite.
     */
    public Map<Rarity, Double> getRarityChances(Bait bait, CastZone zone, TimeOfDay time) {
        Map<Rarity, Double> weights = new EnumMap<>(Rarity.class);
        double total = 0;
        for (Rarity rarity : Rarity.values()) {
            if (getCandidates(bait, time, rarity).isEmpty()) {
                continue;
            }
            double weight = rarity.getBaseWeight() * zone.multiplierFor(rarity);
            weights.put(rarity, weight);
            total += weight;
        }
        for (Map.Entry<Rarity, Double> entry : weights.entrySet()) {
            entry.setValue(entry.getValue() / total);
        }
        return Collections.unmodifiableMap(weights);
    }

    /**
     * Picks the fish that bites.
     *
     * @param bait the bait on the hook
     * @param zone where the cast landed
     * @param time the time of day when the fish bites
     * @return the fish, or null if no fish can bite this bait at this time
     */
    public Fish pickFish(Bait bait, CastZone zone, TimeOfDay time) {
        Map<Rarity, Double> chances = getRarityChances(bait, zone, time);
        if (chances.isEmpty()) {
            return null;
        }
        Rarity chosen = pickRarity(chances);
        List<Fish> candidates = getCandidates(bait, time, chosen);
        return candidates.get(random.nextInt(candidates.size()));
    }

    /**
     * @param bait the bait on the hook
     * @param time the time of day
     * @param rarity a rarity
     * @return the fish of that rarity that are active now and can bite this bait
     */
    public List<Fish> getCandidates(Bait bait, TimeOfDay time, Rarity rarity) {
        return catalog.getAllFish().stream()
                .filter(fish -> fish.getRarity() == rarity)
                .filter(fish -> fish.isActiveAt(time))
                .filter(bait::canAttract)
                .toList();
    }

    private Rarity pickRarity(Map<Rarity, Double> chances) {
        double roll = random.nextDouble();
        double cumulative = 0;
        Rarity last = null;
        for (Map.Entry<Rarity, Double> entry : chances.entrySet()) {
            cumulative += entry.getValue();
            last = entry.getKey();
            if (roll < cumulative) {
                return last;
            }
        }
        return last;
    }
}
