package fishing.model.fish;

import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * Base class for every fish in the game. Each fish is a subclass that gives its name,
 * rarity, picture, time period, description and how it moves in the minigame.
 */
public abstract class Fish {
    /** How much each discovered fish adds to the points (0.08 means +8%). */
    public static final double DISCOVERY_BONUS = 0.08;

    private String name;
    private Rarity rarity;
    private String imageFile;
    private TimeOfDay time;
    private String description;

    /**
     * Only subclasses call this.
     *
     * @param name the fish's name
     * @param rarity how rare it is
     * @param imageFile the picture's file name in images/Fish, like "00.png"
     * @param time the only time period when it bites
     * @param description the short text shown when it is caught
     */
    protected Fish(String name, Rarity rarity, String imageFile, TimeOfDay time, String description) {
        this.name = name;
        this.rarity = rarity;
        this.imageFile = imageFile;
        this.time = time;
        this.description = description;
    }

    /**
     * Makes the behaviours this fish uses in the minigame. New objects are made
     * for every fight because the behaviours keep their own timers.
     *
     * @param random random number generator for behaviours that need it
     * @return the list of behaviours
     */
    public abstract ArrayList<FishBehavior> createBehaviors(Random random);

    /**
     * Checks if the fish bites in this time period.
     *
     * @param time the time period
     * @return true if it bites then
     */
    public boolean isActiveAt(TimeOfDay time) {
        return this.time == time;
    }

    /**
     * Gets the points this fish is worth before the discovery bonus. Most fish use their
     * rarity's base points, but a special fish can override this.
     *
     * @return the base points
     */
    public int getBasePoints() {
        return rarity.getBasePoints();
    }

    /**
     * Works out the points for catching this fish:
     * floor(basePoints * (1 + discoveredFish * 0.08)), doubled if the cast bonus was hit.
     *
     * @param discoveredFish how many different fish the player had discovered before this catch
     * @param castBonus true if the cast bonus is used on this catch
     * @return the points
     */
    public int getPoints(int discoveredFish, boolean castBonus) {
        int points = (int) Math.floor(getBasePoints() * (1 + (float) discoveredFish * DISCOVERY_BONUS));
        if (castBonus) {
            points = points * 2;
        }
        return points;
    }

    /**
     * Called when the player lands this fish. A normal fish gives the player points.
     * Bait fish override this to give bait instead.
     *
     * @param player the player who caught it
     * @param discoveredFish how many different fish the player had discovered before this catch
     * @param castBonus true if the cast bonus is used on this catch
     * @return the points the player got
     */
    public int onCaught(Player player, int discoveredFish, boolean castBonus) {
        int points = getPoints(discoveredFish, castBonus);
        player.addPoints(points);
        return points;
    }

    /**
     * Gets the message shown after catching this fish.
     *
     * @param points the points the player got
     * @param castBonus true if the cast bonus was used on this catch
     * @return the message
     */
    public String getCatchMessage(int points, boolean castBonus) {
        return name + " caught! +" + points + " points";
    }

    /**
     * Gets the fish's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the fish's rarity.
     *
     * @return the rarity
     */
    public Rarity getRarity() {
        return rarity;
    }

    /**
     * Gets the file name of the fish's picture.
     *
     * @return the image file name
     */
    public String getImageFile() {
        return imageFile;
    }

    /**
     * Gets the time period when this fish bites.
     *
     * @return the time period
     */
    public TimeOfDay getTime() {
        return time;
    }

    /**
     * Gets the short text shown when the fish is caught.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name;
    }
}
