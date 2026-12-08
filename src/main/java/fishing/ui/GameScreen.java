package fishing.ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Font;

/**
 * One screen of the game, such as the menu or the shop. The window shows one screen at a time
 * and tells it when it is shown and hidden.
 */
public abstract class GameScreen extends JPanel {

    /** The window this screen belongs to. Subclasses use it to reach the game state and switch screens. */
    protected final GameWindow window;

    /**
     * @param window the window this screen belongs to
     */
    protected GameScreen(GameWindow window) {
        this.window = window;
    }

    /** Called each time this screen is shown. By default it refreshes what the screen displays. */
    public void onEnter() {
        refresh();
    }

    /** Called when the game leaves this screen. Stop timers here. */
    public void onExit() {
    }

    /** Updates what the screen shows from the game state, such as points and bait counts. */
    protected abstract void refresh();

    /**
     * @param text the label's text
     * @param font the label's font
     * @return a label in the game's text colour
     */
    protected JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(Palette.TEXT);
        return label;
    }

    /**
     * @param text the button's text
     * @param action what the button does
     * @return a button that can't take keyboard focus, so SPACE never presses it
     */
    protected JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(Palette.HEADING_FONT);
        button.setFocusable(false);
        button.addActionListener(event -> action.run());
        return button;
    }
}
