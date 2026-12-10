package fishing.logic;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.*;
import fishing.model.fish.ConfigFish;
import fishing.model.fish.Fish;
import fishing.model.fish.GoldWormfish;
import fishing.model.fish.Goldfish;
import fishing.model.fish.Wormfish;

import java.util.List;
import java.util.Random;
import java.util.function.Function;

/**
 * Every fish species in the game, taken from the design spreadsheet. There are 30 fish, each
 * with its own name, rarity, active time, picture and flavour description.
 * <p>
 * For the ordinary fish, the movement pattern is chosen from the fish's rarity and the time of
 * day it bites: see {@link #behaviorFor(Rarity, TimeOfDay)}. The special Wormfish, Goldfish and
 * Gold Wormfish classes define their own movement because they also override what they give
 * when caught.
 */
public class FishCatalog {

    public static final Function<Random, List<FishBehavior>> GENTLE =
            random -> List.of(new BobbingBehavior(0.20, 3.0));
    public static final Function<Random, List<FishBehavior>> QUICK =
            random -> List.of(new BobbingBehavior(0.25, 2.0));
    public static final Function<Random, List<FishBehavior>> SINKING =
            random -> List.of(new SinkingBehavior(0.35, random));
    public static final Function<Random, List<FishBehavior>> BOB_AND_HIDE =
            random -> List.of(new BobbingBehavior(0.12, 3.0), new HidingBehavior(1, 2));
    public static final Function<Random, List<FishBehavior>> BOB_AND_JOLT =
            random -> List.of(new BobbingBehavior(0.12, 2.5), new JoltingBehavior(0.20, 1.5, 3.0, random));
    public static final Function<Random, List<FishBehavior>> RESTLESS =
            random -> List.of(new BobbingBehavior(0.18, 2.6),
                    new JoltingBehavior(0.20, 3, 3, random),
                    new SinkingBehavior(0.3, random));
    public static final Function<Random, List<FishBehavior>> TRICKY =
            random -> List.of(new BobbingBehavior(0.18, 2.6),
                    new JoltingBehavior(0.20, 1.8, 3.2, random),
                    new TrickingBehavior(2, 2.0, 1.2, random));
    public static final Function<Random, List<FishBehavior>> SSR_MOVES =
            random -> List.of(new BobbingBehavior(0.20, 3.0),
                    new JoltingBehavior(0.20, 2.0, 3.5, random),
                    new HidingBehavior(6.0, 1.0),
                    new TrickingBehavior(5, 2.0, 1.2, random));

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
     * Builds the game's catalog from the 30 fish in the design table.
     *
     * @return the catalog with every species
     */
    public static FishCatalog createDefault() {
        return new FishCatalog(List.of(
                fish(0, "Trout", Rarity.COMMON, TimeOfDay.DAY,
                        "As basic as they come."),
                fish(1, "Clownfish", Rarity.COMMON, TimeOfDay.DAY,
                        "You found Nemo."),
                fish(2, "Tuna", Rarity.COMMON, TimeOfDay.DAY,
                        "Can't Tuna Sandwich."),
                fish(3, "Guppy", Rarity.COMMON, TimeOfDay.DAY,
                        "Fairly uninteresting."),
                fish(4, "Koi Fish", Rarity.COMMON, TimeOfDay.DAY,
                        "I'm running out of ideas on what to write."),
                fish(5, "Catfish", Rarity.COMMON, TimeOfDay.AFTERNOON,
                        "Stay safe on the internet."),
                fish(6, "Salmon", Rarity.COMMON, TimeOfDay.AFTERNOON,
                        "What?"),
                fish(7, "Cod", Rarity.COMMON, TimeOfDay.AFTERNOON,
                        "Call of Duty Fish."),
                fish(8, "Blobfish", Rarity.COMMON, TimeOfDay.AFTERNOON,
                        "Please be nice to the Blobfish."),
                fish(9, "Carp", Rarity.COMMON, TimeOfDay.AFTERNOON,
                        "Larp Fish."),
                fish(10, "Starfish", Rarity.COMMON, TimeOfDay.NIGHT,
                        "5 stars and 5 points for creativity please Ajarn."),
                fish(11, "Blue Tang", Rarity.COMMON, TimeOfDay.NIGHT,
                        "You found Dory."),
                fish(12, "Stingray", Rarity.COMMON, TimeOfDay.NIGHT,
                        "Flat and smooth."),
                fish(13, "Pufferfish", Rarity.COMMON, TimeOfDay.NIGHT,
                        "Jesse, look at me, you are a blowfish. What does the blowfish do, Jesse?"),
                fish(14, "Eel", Rarity.COMMON, TimeOfDay.NIGHT,
                        "Serpent of the sea."),

                // Wormfish gives WormBait when landed, and still counts toward the collection.
                new Wormfish(),
                new Goldfish(),
                fish(17, "Anglerfish", Rarity.RARE, TimeOfDay.DAY,
                        "Look who's laughing now."),
                fish(18, "Stargazer", Rarity.RARE, TimeOfDay.AFTERNOON,
                        "Ugliest creature known to man."),
                fish(19, "Chippy", Rarity.RARE, TimeOfDay.AFTERNOON,
                        "Fish n Chips Friend"),
                fish(20, "Kingfisher", Rarity.RARE, TimeOfDay.NIGHT,
                        "...I don't think that's a fish bro."),
                fish(21, "Bladderfish", Rarity.RARE, TimeOfDay.NIGHT,
                        "Going Below Zero with this one."),

                // Gold Wormfish gives GoldWormBait when landed, and still counts toward the collection.
                new GoldWormfish(),
                fish(23, "Classified", Rarity.SUPER_RARE, TimeOfDay.AFTERNOON,
                        "[Information Redacted to Maintain Peace and Order]"),
                fish(24, "nullptr", Rarity.SUPER_RARE, TimeOfDay.AFTERNOON,
                        "java.lang.ArrayIndexOutOfBoundsException: Index 224 out of bounds for length 30"),
                fish(25, "Blue Ray", Rarity.SUPER_RARE, TimeOfDay.NIGHT,
                        "May unexpectedly play audio."),
                fish(26, "Wireshark", Rarity.SUPER_RARE, TimeOfDay.NIGHT,
                        "HTTP/1.1 429 Too Many Requests"),
                fish(27, "Phishing Link", Rarity.SUPER_RARE, TimeOfDay.NIGHT,
                        "Your connection to this fish is not secure."),
                fish(28, "Steamhappy", Rarity.SSR, TimeOfDay.NIGHT,
                        "I LOVE FISHING"),
                fish(29, "Tung Tung", Rarity.SSR, TimeOfDay.NIGHT,
                        "Three tungs before the sahur no more no less.")
        ));
    }

    /**
     * Picks the movement recipe from the fish's rarity and the time of day it bites.
     * Common fish are calm, Rare fish get one extra trick, Super Rare fish are more restless,
     * and SSR fish use every trick at once.
     *
     * @param rarity the fish's rarity
     * @param time the period when it bites
     * @return the behaviour factory for that combination
     */
    public static Function<Random, List<FishBehavior>> behaviorFor(Rarity rarity, TimeOfDay time) {
        switch (rarity) {
            case COMMON:
                switch (time) {
                    case DAY:
                        return GENTLE;
                    case AFTERNOON:
                        return QUICK;
                    case NIGHT:
                        return SINKING;
                    default:
                        return GENTLE;
                }
            case RARE:
                switch (time) {
                    case DAY:
                        return BOB_AND_HIDE;
                    case AFTERNOON:
                        return BOB_AND_JOLT;
                    case NIGHT:
                        return BOB_AND_JOLT;
                    default:
                        return BOB_AND_JOLT;
                }
            case SUPER_RARE:
                switch (time) {
                    case DAY:
                        return RESTLESS;
                    case AFTERNOON:
                        return RESTLESS;
                    case NIGHT:
                        return TRICKY;
                    default:
                        return RESTLESS;
                }
            case SSR:
                return SSR_MOVES;
            default:
                return GENTLE;
        }
    }

    private static ConfigFish fish(int id, String name, Rarity rarity, TimeOfDay time,
                                   String description) {
        return new ConfigFish(name, rarity, String.format("%02d.png", id),
                description, behaviorFor(rarity, time), time);
    }

    /** @return every species, including Wormfish and Gold Wormfish; read-only */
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
