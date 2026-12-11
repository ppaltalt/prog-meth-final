package fishing.ui;

import fishing.logic.GameState;
import fishing.model.TimeOfDay;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The main menu. From here you can go fishing, open the shop or the collection.
 */
public class MenuScreen extends GameScreen {
    private Canvas background;
    private Label statsLabel;
    private Button fishButton;
    private Button shopButton;
    private Button collectionButton;
    private Button quitButton;

    /**
     * Creates the menu screen.
     *
     * @param window the game window
     */
    public MenuScreen(GameWindow window) {
        super(window);
        background = new Canvas(GameWindow.SCREEN_WIDTH, GameWindow.SCREEN_HEIGHT);

        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(16, 24, 16, 24));
        box.setBackground(makeBackground(Palette.PANEL));
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Label title = makeLabel("Fishing Game", Palette.TITLE_FONT);
        statsLabel = makeLabel("", Palette.BODY_FONT);
        VBox.setMargin(statsLabel, new Insets(0, 0, 18, 0));

        ButtonHandler handler = new ButtonHandler();
        fishButton = makeMenuButton("Go Fishing", handler);
        shopButton = makeMenuButton("Shop", handler);
        collectionButton = makeMenuButton("Collection", handler);
        quitButton = makeMenuButton("Quit", handler);
        VBox.setMargin(collectionButton, new Insets(0, 0, 10, 0));


        box.getChildren().add(title);
        box.getChildren().add(statsLabel);
        box.getChildren().add(fishButton);
        box.getChildren().add(shopButton);
        box.getChildren().add(collectionButton);
        box.getChildren().add(quitButton);

        getChildren().add(background);
        getChildren().add(box);
    }

    private Button makeMenuButton(String text, ButtonHandler handler) {
        Button button = makeButton(text);
        button.setPrefSize(260, 46);
        button.setOnAction(handler);
        return button;
    }

    @Override
    public void onEnter() {
        GameState game = window.getGame();
        statsLabel.setText("Points: " + game.getPlayer().getPoints()
                + "     Collection: " + game.getCollection().getSpeciesCaught()
                + " / " + game.getCatalog().getFishCount()
                + "     Time: " + game.getClock().getTimeOfDay().getDisplayName());
        drawBackground();
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ENTER) {
            window.showScreen(GameWindow.FISHING);
        }
    }

    private void drawBackground() {
        GraphicsContext gc = background.getGraphicsContext2D();
        TimeOfDay time = window.getGame().getClock().getTimeOfDay();
        double horizon = GameWindow.SCREEN_HEIGHT * 55 / 100;
        gc.setFill(Palette.getSkyColor(time));
        gc.fillRect(0, 0, GameWindow.SCREEN_WIDTH, horizon);
        gc.setFill(Palette.getWaterColor(time));
        gc.fillRect(0, horizon, GameWindow.SCREEN_WIDTH, GameWindow.SCREEN_HEIGHT - horizon);
    }

    /**
     * Handles clicks on the menu buttons.
     */
    private class ButtonHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            if (e.getSource() == fishButton) {
                window.showScreen(GameWindow.FISHING);
            } else if (e.getSource() == shopButton) {
                window.showScreen(GameWindow.SHOP);
            } else if (e.getSource() == collectionButton) {
                window.showScreen(GameWindow.COLLECTION);
            } else if (e.getSource() == quitButton) {
                Platform.exit();
            }
        }
    }
}
