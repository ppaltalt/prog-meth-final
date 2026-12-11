package fishing.ui;

import fishing.logic.GameState;
import fishing.model.FishCollection;
import fishing.model.fish.Fish;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;

/**
 * The collection book. Shows a card for each of the 30 fish. Fish you haven't caught yet show as "???".
 * The goal of the game is to fill it.
 */
public class CollectionScreen extends GameScreen {
    private static final int COLUMNS = 4;

    private Label titleLabel;
    private GridPane grid;

    /**
     * Creates the collection screen.
     *
     * @param window the game window
     */
    public CollectionScreen(GameWindow window) {
        super(window);
        setBackground(makeBackground(Color.rgb(30, 45, 75)));

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(24, 32, 24, 32));

        titleLabel = makeLabel("", Palette.TITLE_FONT);
        BorderPane.setMargin(titleLabel, new Insets(0, 0, 16, 0));
        layout.setTop(titleLabel);

        grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        layout.setCenter(scroll);

        HBox bottom = new HBox();
        bottom.setAlignment(Pos.CENTER_RIGHT);
        bottom.setPadding(new Insets(16, 0, 0, 0));
        bottom.getChildren().add(makeBackButton());
        layout.setBottom(bottom);

        getChildren().add(layout);
    }

    @Override
    public void onEnter() {
        GameState game = window.getGame();
        FishCollection collection = game.getCollection();
        ArrayList<Fish> allFish = game.getCatalog().getAllFish();

        String title = "Collection  " + collection.getSpeciesCaught() + " / " + allFish.size();
        if (game.isCollectionComplete()) {
            title += "  -  Complete!";
        }
        titleLabel.setText(title);

        grid.getChildren().clear();
        for (int i = 0; i < allFish.size(); i++) {
            grid.add(makeCard(allFish.get(i), collection), i % COLUMNS, i / COLUMNS);
        }
    }

    private VBox makeCard(Fish fish, FishCollection collection) {
        boolean caught = collection.hasCaught(fish);
        VBox card = new VBox(2);
        card.setPrefWidth(210);
        card.setPadding(new Insets(10, 12, 10, 12));
        card.setBackground(makeBackground(Palette.PANEL));

        Image image = window.getImages().get("Fish/" + fish.getImageFile());
        if (caught && image != null) {
            ImageView picture = new ImageView(image);
            picture.setFitWidth(48);
            picture.setFitHeight(48);
            picture.setSmooth(false);
            card.getChildren().add(picture);
        } else {
            Label unknown = makeLabel("?", Palette.BIG_FONT);
            unknown.setTextFill(Color.GRAY);
            unknown.setPrefHeight(48);
            card.getChildren().add(unknown);
        }

        Label name;
        Label count;
        if (caught) {
            name = makeLabel(fish.getName(), Palette.HEADING_FONT);
            count = makeLabel("Caught: " + collection.getCatchCount(fish), Palette.SMALL_FONT);
        } else {
            name = makeLabel("???", Palette.HEADING_FONT);
            count = makeLabel("Not caught yet", Palette.SMALL_FONT);
        }
        Label rarity = makeLabel(fish.getRarity().getDisplayName(), Palette.BODY_FONT);
        rarity.setTextFill(Palette.getRarityColor(fish.getRarity()));
        Label times = makeLabel("Bites in: " + fish.getTime().getDisplayName(), Palette.SMALL_FONT);

        card.getChildren().add(name);
        card.getChildren().add(rarity);
        card.getChildren().add(times);
        card.getChildren().add(count);
        return card;
    }
}
