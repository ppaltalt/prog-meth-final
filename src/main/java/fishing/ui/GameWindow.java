package fishing.ui;

import fishing.logic.GameState;
import fishing.util.ImageLoader;
import fishing.util.SoundManager;

import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.util.HashMap;

/**
 * The main window. It has one Scene, and changing screens swaps the Scene's root
 * to a different GameScreen.
 */
public class GameWindow {
    /** Window width in pixels. */
    public static final int SCREEN_WIDTH = 960;
    /** Window height in pixels. */
    public static final int SCREEN_HEIGHT = 640;

    /** Name of the menu screen. */
    public static final String MENU = "menu";
    /** Name of the fishing screen. */
    public static final String FISHING = "fishing";
    /** Name of the shop screen. */
    public static final String SHOP = "shop";
    /** Name of the collection screen. */
    public static final String COLLECTION = "collection";

    private GameState game = new GameState();
    private SoundManager sounds = new SoundManager();
    private ImageLoader images = new ImageLoader();

    private Stage stage;
    private Scene scene;
    private HashMap<String, GameScreen> screens = new HashMap<>();
    private String currentScreen = null;
    private String previousScreen = MENU;

    /**
     * Creates all the screens, puts them in the stage and shows the menu.
     *
     * @param stage the window that JavaFX gave us
     */
    public GameWindow(Stage stage) {
        this.stage = stage;

        screens.put(MENU, new MenuScreen(this));
        screens.put(FISHING, new FishingScreen(this));
        screens.put(SHOP, new ShopScreen(this));
        screens.put(COLLECTION, new CollectionScreen(this));

        scene = new Scene(screens.get(MENU), SCREEN_WIDTH, SCREEN_HEIGHT);
        scene.setOnKeyPressed(new KeyPressHandler());
        scene.setOnKeyReleased(new KeyReleaseHandler());

        stage.setTitle("Fishing Game");
        stage.setScene(scene);
        stage.setResizable(false);
        showScreen(MENU);
    }

    /**
     * Changes to another screen.
     *
     * @param name the screen's name, like GameWindow.SHOP
     */
    public void showScreen(String name) {
        if (currentScreen != null) {
            screens.get(currentScreen).onExit();
            previousScreen = currentScreen;
        }
        currentScreen = name;
        scene.setRoot(screens.get(name));
        screens.get(name).onEnter();
        screens.get(name).requestFocus();
    }

    /**
     * Goes back to the screen before this one (for example from the shop back to the lake).
     */
    public void goBack() {
        if (previousScreen.equals(currentScreen)) {
            showScreen(MENU);
        } else {
            showScreen(previousScreen);
        }
    }

    /**
     * Gets the game state.
     *
     * @return the game state
     */
    public GameState getGame() {
        return game;
    }

    /**
     * Gets the sound player.
     *
     * @return the sound manager
     */
    public SoundManager getSounds() {
        return sounds;
    }

    /**
     * Gets the image loader.
     *
     * @return the image loader
     */
    public ImageLoader getImages() {
        return images;
    }

    /**
     * Gets the JavaFX stage (the real window).
     *
     * @return the stage
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Sends key presses to the screen that is showing.
     */
    private class KeyPressHandler implements EventHandler<KeyEvent> {
        @Override
        public void handle(KeyEvent e) {
            screens.get(currentScreen).keyPressed(e.getCode());
        }
    }

    /**
     * Sends key releases to the screen that is showing.
     */
    private class KeyReleaseHandler implements EventHandler<KeyEvent> {
        @Override
        public void handle(KeyEvent e) {
            screens.get(currentScreen).keyReleased(e.getCode());
        }
    }
}
