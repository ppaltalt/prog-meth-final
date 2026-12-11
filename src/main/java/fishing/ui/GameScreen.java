package fishing.ui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Base class for all the screens (menu, fishing, shop, collection).
 * The window calls onEnter() when a screen is shown and onExit() when it's hidden,
 * and sends it the keys that are pressed.
 */
public abstract class GameScreen extends StackPane {
    /** The window this screen is in. Used to get the game state and change screens. */
    protected GameWindow window;

    /**
     * Creates a screen.
     *
     * @param window the game window
     */
    protected GameScreen(GameWindow window) {
        this.window = window;
    }

    /**
     * Called every time the screen is shown. Screens update their labels here.
     */
    public abstract void onEnter();

    /**
     * Called when the screen is hidden. Does nothing unless a screen overrides it.
     */
    public void onExit() {
    }

    /**
     * Called when a key is pressed on this screen. ESC goes back unless a screen overrides it.
     *
     * @param key the key
     */
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE) {
            window.goBack();
        }
    }

    /**
     * Called when a key is let go on this screen. Does nothing unless a screen overrides it.
     *
     * @param key the key
     */
    public void keyReleased(KeyCode key) {
    }

    /**
     * Makes a white label.
     *
     * @param text the text
     * @param font the font
     * @return the label
     */
    protected Label makeLabel(String text, Font font) {
        Label label = new Label(text);
        label.setFont(font);
        label.setTextFill(Palette.TEXT);
        return label;
    }

    /**
     * Makes a button. The button can't get keyboard focus, otherwise SPACE would click it.
     *
     * @param text the button text
     * @return the button
     */
    protected Button makeButton(String text) {
        Button button = new Button(text);
        button.setFont(Palette.HEADING_FONT);
        button.setFocusTraversable(false);
        return button;
    }

    /**
     * Makes a "Back" button that goes back to the screen we came from.
     *
     * @return the button
     */
    protected Button makeBackButton() {
        Button button = makeButton("Back");
        button.setOnAction(new BackHandler());
        return button;
    }

    /**
     * Makes a plain one colour background.
     *
     * @param color the colour
     * @return the background
     */
    protected Background makeBackground(Color color) {
        return new Background(new BackgroundFill(color, null, null));
    }

    /**
     * Goes back to the last screen when the back button is clicked.
     */
    private class BackHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            window.goBack();
        }
    }
}
