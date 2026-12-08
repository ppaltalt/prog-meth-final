package fishing.logic;

import fishing.model.FishCollection;
import fishing.model.Player;

import java.util.Objects;
import java.util.Random;

/**
 * Everything one game needs, in one place: the player, their collection, the fish, the shop,
 * the clock and the random number source. Screens get what they need from here.
 */
public class GameState {

    /** Points a new player starts with. */
    public static final int STARTING_POINTS = 0;

    private final Player player;
    private final FishCollection collection = new FishCollection();
    private final FishCatalog catalog;
    private final CatchPicker catchPicker;
    private final Shop shop;
    private final Random random;
    private GameClock clock;

    /**
     * @param player the player
     * @param catalog the fish in the game
     * @param shop the shop
     * @param clock tells the time of day
     * @param random source of randomness; pass a seeded one in tests
     */
    public GameState(Player player, FishCatalog catalog, Shop shop, GameClock clock, Random random) {
        this.player = Objects.requireNonNull(player);
        this.catalog = Objects.requireNonNull(catalog);
        this.shop = Objects.requireNonNull(shop);
        this.clock = Objects.requireNonNull(clock);
        this.random = Objects.requireNonNull(random);
        this.catchPicker = new CatchPicker(catalog, random);
    }

    /** @return a new game that reads the real clock */
    public static GameState createNewGame() {
        return new GameState(new Player(STARTING_POINTS), FishCatalog.createDefault(),
                Shop.createDefault(), new SystemGameClock(), new Random());
    }

    /** @return the player */
    public Player getPlayer() {
        return player;
    }

    /** @return the species the player has caught */
    public FishCollection getCollection() {
        return collection;
    }

    /** @return every fish in the game */
    public FishCatalog getCatalog() {
        return catalog;
    }

    /** @return picks which fish bites */
    public CatchPicker getCatchPicker() {
        return catchPicker;
    }

    /** @return the shop */
    public Shop getShop() {
        return shop;
    }

    /** @return the clock in use */
    public GameClock getClock() {
        return clock;
    }

    /**
     * Swaps the clock, for example to a {@link FixedGameClock} for the demo mode.
     *
     * @param clock the new clock
     */
    public void setClock(GameClock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    /** @return the random number source shared by the game */
    public Random getRandom() {
        return random;
    }

    /** @return true when every collectible species has been caught */
    public boolean isCollectionComplete() {
        return collection.isComplete(catalog.getCollectibleCount());
    }
}
