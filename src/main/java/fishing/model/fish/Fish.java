package fishing.model.fish;

import fishing.model.CatchReward;
import fishing.model.FishCollection;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.FishBehavior;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * A fish species. Each of the game's fish is its own subclass that sets its name, rarity,
 * active times and the behaviours it uses in the minigame.
 */
public abstract class Fish {

    /** Share added to a catch's points for every unique species already discovered. */
    public static final double DISCOVERY_BONUS_PER_FISH = 0.08;

    private final String name;
    private final Rarity rarity;
    private final String imageFile;
    private final String description;
    private final Set<TimeOfDay> activeTimes;

    /**
     * @param name the name shown to the player
     * @param rarity how rare the fish is
     * @param imageFile its picture's file name in resources/images/Fish, such as "carp.png"
     * @param description the short flavour text shown on the catch card and in the collection
     * @param activeTimes when it can bite; pass none for "all day"
     */
    protected Fish(String name, Rarity rarity, String imageFile, String description,
                   TimeOfDay... activeTimes) {
        this.name = Objects.requireNonNull(name);
        this.rarity = Objects.requireNonNull(rarity);
        this.imageFile = imageFile;
        this.description = Objects.requireNonNull(description);
        if (activeTimes.length == 0) {
            this.activeTimes = EnumSet.allOf(TimeOfDay.class);
        } else {
            this.activeTimes = EnumSet.copyOf(Arrays.asList(activeTimes));
        }
    }

    /** @return the name shown to the player */
    public String getName() {
        return name;
    }

    /** @return how rare the fish is */
    public Rarity getRarity() {
        return rarity;
    }

    /** @return its picture's file name in resources/images/Fish */
    public String getImageFile() {
        return imageFile;
    }

    /** @return the flavour text shown on the catch card and in the collection */
    public String getDescription() {
        return description;
    }

    /** @return when it can bite; read-only */
    public Set<TimeOfDay> getActiveTimes() {
        return Collections.unmodifiableSet(activeTimes);
    }

    /**
     * @param time a time of day
     * @return true if the fish can bite then
     */
    public boolean isActiveAt(TimeOfDay time) {
        return activeTimes.contains(time);
    }

    /**
     * Makes new behaviour objects for one minigame fight. Each fish class decides how it moves.
     *
     * @param random source of randomness for behaviours that need it
     * @return the behaviours, at least one
     */
    public abstract List<FishBehavior> createBehaviors(Random random);

    /**
     * @return true if this counts toward the collection; special catches return false
     */
    public boolean isCollectible() {
        return true;
    }

    /**
     * The points this fish is worth before the discovery bonus. Most fish use their rarity's
     * base points; a special fish can override this.
     *
     * @return the base points
     */
    public int getBasePoints() {
        return rarity.getBasePoints();
    }

    /**
     * Applies the discovery bonus and, if earned, the cast bonus.
     *
     * @param discoveredFish how many unique species the player had already discovered
     * @param castBonus true if the cast bonus doubles this catch
     * @return the points to award
     */
    public int pointsFor(int discoveredFish, boolean castBonus) {
        int points = (int) Math.floor(getBasePoints() * (1 + discoveredFish * DISCOVERY_BONUS_PER_FISH));
        return castBonus ? points * 2 : points;
    }

    /**
     * What happens when this fish is landed. By default the player earns points and the species
     * goes in the collection. Special catches override this.
     *
     * @param player the player who caught it
     * @param collection the player's collection
     * @param random source of randomness
     * @return what the player got, for the catch card
     */
    public CatchReward onCaught(Player player, FishCollection collection, Random random) {
        return onCaught(player, collection, random, false);
    }

    /**
     * What happens when this fish is landed, taking the cast bonus into account.
     *
     * @param player the player who caught it
     * @param collection the player's collection
     * @param random source of randomness
     * @param castBonus true if the cast bonus doubles points and bait rewards
     * @return what the player got, for the catch card
     */
    public CatchReward onCaught(Player player, FishCollection collection, Random random, boolean castBonus) {
        int points = pointsFor(collection.getSpeciesCaught(), castBonus);
        player.earn(points);
        boolean isNew = collection.record(this);
        String message = name + " caught! +" + points + " points";
        return new CatchReward(this, points, isNew, message);
    }

    @Override
    public String toString() {
        return name;
    }
}
