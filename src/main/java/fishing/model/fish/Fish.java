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

    private final String name;
    private final Rarity rarity;
    private final String imageFile;
    private final Set<TimeOfDay> activeTimes;

    /**
     * @param name the name shown to the player
     * @param rarity how rare the fish is
     * @param imageFile its picture's file name in resources/images/fish, such as "carp.png"
     * @param activeTimes when it can bite; pass none for "all day"
     */
    protected Fish(String name, Rarity rarity, String imageFile, TimeOfDay... activeTimes) {
        this.name = Objects.requireNonNull(name);
        this.rarity = Objects.requireNonNull(rarity);
        this.imageFile = imageFile;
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

    /** @return its picture's file name in resources/images/fish */
    public String getImageFile() {
        return imageFile;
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
     * @param random source of randomness
     * @return points this catch is worth, within its rarity's range
     */
    public int rollPoints(Random random) {
        int range = rarity.getMaxPoints() - rarity.getMinPoints();
        return rarity.getMinPoints() + random.nextInt(range + 1);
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
        int points = rollPoints(random);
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
