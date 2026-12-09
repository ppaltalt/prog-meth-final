package fishing;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.FishBehavior;
import fishing.model.fish.Fish;

import java.util.List;
import java.util.Random;

/**
 * A fish for tests, with whatever rarity, times and behaviours a test needs.
 */
public final class TestFish extends Fish {

    private final List<FishBehavior> behaviors;

    public TestFish(String name, Rarity rarity, TimeOfDay... activeTimes) {
        this(name, rarity, List.of(), activeTimes);
    }

    public TestFish(String name, Rarity rarity, List<FishBehavior> behaviors, TimeOfDay... activeTimes) {
        super(name, rarity, "test.png", "A test fish.", activeTimes);
        this.behaviors = behaviors;
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return behaviors;
    }
}
