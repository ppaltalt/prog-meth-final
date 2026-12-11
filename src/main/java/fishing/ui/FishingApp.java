package fishing.ui;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * The JavaFX application. JavaFX calls start() with the window (the Stage) once it is ready.
 */
public class FishingApp extends Application {
    private GameWindow window;

    /**
     * Creates the application. JavaFX calls this itself.
     */
    public FishingApp() {
    }

    @Override
    public void start(Stage stage) {
        window = new GameWindow(stage);
        stage.show();
    }

    @Override
    public void stop() {
        window.getSounds().close();
    }
}
