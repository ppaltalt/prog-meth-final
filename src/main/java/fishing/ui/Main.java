package fishing.ui;

import javafx.application.Application;

/**
 * Starts the game. This is the main class in the jar file.
 * It doesn't extend Application itself, because then "java -jar" would complain that
 * JavaFX is missing when JavaFX is inside the jar instead of on the module path.
 */
public class Main {
    /**
     * Not used, everything happens in main().
     */
    public Main() {
    }

    /**
     * Starts JavaFX with the FishingApp class.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Application.launch(FishingApp.class, args);
    }
}
