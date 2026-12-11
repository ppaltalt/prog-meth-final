package fishing;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.FishBehavior;
import fishing.model.fish.Fish;

import java.util.ArrayList;
import java.util.Random;

/**
 * A fake fish for the tests. We can give it any rarity, time period and behaviours we want.
 */
public class TestFish extends Fish {
    private ArrayList<FishBehavior> behaviors = new ArrayList<>();

    public TestFish(String name, Rarity rarity) {
        this(name, rarity, TimeOfDay.DAY);
    }

    public TestFish(String name, Rarity rarity, TimeOfDay time) {
        super(name, rarity, "test.png", time, "A test fish.");
    }

    public TestFish(String name, Rarity rarity, ArrayList<FishBehavior> behaviors) {
        this(name, rarity, TimeOfDay.DAY);
        this.behaviors = behaviors;
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return behaviors;
    }
}
