package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;

/**
 * A data-driven fish species: its name, rarity, picture, active times and behaviour factory are
 * passed in, so the catalog can define many simple species without a class for each one.
 */
public class ConfigFish extends Fish {

    private final Function<Random, List<FishBehavior>> behaviorFactory;

    /**
     * @param name the name shown to the player
     * @param rarity how rare the fish is
     * @param imageFile its picture's file name in resources/images/Fish
     * @param description the short flavour text shown on the catch card and in the collection
     * @param behaviorFactory makes the behaviours for one fight
     * @param activeTimes when it can bite; pass none for "all day"
     */
    public ConfigFish(String name, Rarity rarity, String imageFile, String description,
                      Function<Random, List<FishBehavior>> behaviorFactory, TimeOfDay... activeTimes) {
        super(name, rarity, imageFile, description, activeTimes);
        this.behaviorFactory = Objects.requireNonNull(behaviorFactory);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return behaviorFactory.apply(random);
    }
}
