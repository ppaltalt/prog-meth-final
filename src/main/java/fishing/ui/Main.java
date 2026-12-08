package fishing.ui;

import fishing.logic.GameState;

import javax.swing.SwingUtilities;

/**
 * Starts the game. This is the main class of the exported jar.
 */
public final class Main {

    private Main() {
    }

    /**
     * Opens the game window.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow(GameState.createNewGame()).setVisible(true));
    }
}
