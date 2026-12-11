package fishing.logic;

import fishing.model.FishCollection;
import fishing.model.Player;

import java.util.Random;

/**
 * Holds everything for one game: the player, the collection, the fish list,
 * the shop and the clock. The screens get what they need from here.
 */
public class GameState {
    private Player player;
    private FishCollection collection;
    private FishCatalog catalog;
    private CatchPicker catchPicker;
    private Shop shop;
    private GameClock clock;
    private Random random;

    /**
     * Starts a new game with all the fish and the real clock.
     */
    public GameState() {
        this(new FishCatalog(), new Random());
    }

    /**
     * Starts a new game with a given fish list and random generator.
     * The tests use this so the results are the same every time.
     *
     * @param catalog the fish in the game
     * @param random random number generator
     */
    public GameState(FishCatalog catalog, Random random) {
        this.catalog = catalog;
        this.random = random;
        player = new Player(0);
        collection = new FishCollection();
        catchPicker = new CatchPicker(catalog, random);
        shop = new Shop();
        clock = new GameClock();
    }

    /**
     * Checks if every fish has been caught (the goal of the game).
     *
     * @return true if the collection is complete
     */
    public boolean isCollectionComplete() {
        return collection.getSpeciesCaught() >= catalog.getFishCount();
    }

    /**
     * Gets the player.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the player's fish collection.
     *
     * @return the collection
     */
    public FishCollection getCollection() {
        return collection;
    }

    /**
     * Gets the list of all fish.
     *
     * @return the catalog
     */
    public FishCatalog getCatalog() {
        return catalog;
    }

    /**
     * Gets the object that picks which fish bites.
     *
     * @return the catch picker
     */
    public CatchPicker getCatchPicker() {
        return catchPicker;
    }

    /**
     * Gets the shop.
     *
     * @return the shop
     */
    public Shop getShop() {
        return shop;
    }

    /**
     * Gets the game clock.
     *
     * @return the clock
     */
    public GameClock getClock() {
        return clock;
    }

    /**
     * Gets the random number generator used by the game.
     *
     * @return the random generator
     */
    public Random getRandom() {
        return random;
    }
}
