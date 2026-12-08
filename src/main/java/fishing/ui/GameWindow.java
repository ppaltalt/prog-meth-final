package fishing.ui;

import fishing.logic.GameState;
import fishing.util.ImageLoader;
import fishing.util.SoundManager;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.Map;

/**
 * The game's window. Holds every screen and shows one at a time.
 */
public class GameWindow extends JFrame {

    /** Width of the play area, in pixels. */
    public static final int SCREEN_WIDTH = 960;
    /** Height of the play area, in pixels. */
    public static final int SCREEN_HEIGHT = 640;
    /** Name of the menu screen. */
    public static final String MENU = "menu";
    /** Name of the fishing screen. */
    public static final String FISHING = "fishing";
    /** Name of the shop screen. */
    public static final String SHOP = "shop";
    /** Name of the collection screen. */
    public static final String COLLECTION = "collection";

    private final GameState state;
    private final SoundManager sounds = new SoundManager();
    private final ImageLoader images = new ImageLoader();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final Map<String, GameScreen> screens = new HashMap<>();
    private GameScreen currentScreen;
    private String currentName;
    private String previousName = MENU;

    /**
     * @param state the game to show
     */
    public GameWindow(GameState state) {
        super("Untitled Fishing Game");
        this.state = state;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addScreen(MENU, new MenuScreen(this));
        addScreen(FISHING, new FishingScreen(this));
        addScreen(SHOP, new ShopScreen(this));
        addScreen(COLLECTION, new CollectionScreen(this));
        cardPanel.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setContentPane(cardPanel);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        showScreen(MENU);
    }

    private void addScreen(String name, GameScreen screen) {
        screens.put(name, screen);
        cardPanel.add(screen, name);
    }

    /**
     * Switches to another screen.
     *
     * @param name one of {@link #MENU}, {@link #FISHING}, {@link #SHOP} or {@link #COLLECTION}
     */
    public void showScreen(String name) {
        GameScreen next = screens.get(name);
        if (next == null) {
            throw new IllegalArgumentException("No screen called " + name);
        }
        if (currentScreen != null) {
            currentScreen.onExit();
            previousName = currentName;
        }
        currentScreen = next;
        currentName = name;
        cards.show(cardPanel, name);
        next.onEnter();
    }

    /** Goes back to the screen shown before this one, for example from the shop back to the lake. */
    public void goBack() {
        showScreen(previousName == null || previousName.equals(currentName) ? MENU : previousName);
    }

    /** @return the game being played */
    public GameState getGameState() {
        return state;
    }

    /** @return plays sound effects */
    public SoundManager getSounds() {
        return sounds;
    }

    /** @return loads pictures */
    public ImageLoader getImages() {
        return images;
    }
}
