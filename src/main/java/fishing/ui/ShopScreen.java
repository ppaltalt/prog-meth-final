package fishing.ui;

import fishing.logic.GameState;
import fishing.model.NotEnoughPointsException;
import fishing.model.Purchasable;
import fishing.model.Inventory;
import fishing.model.bait.BlueBait;
import fishing.model.bait.GoldWormBait;
import fishing.model.bait.MegaBait;
import fishing.model.bait.WormBait;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * The shop screen. Shows every item for sale and lets the player buy them with points.
 */
public class ShopScreen extends GameScreen {
    private Label pointsLabel;
    private Label baitLabel;
    private Label messageLabel;

    /**
     * Creates the shop screen.
     *
     * @param window the game window
     */
    public ShopScreen(GameWindow window) {
        super(window);
        setBackground(makeBackground(Color.rgb(40, 55, 85)));

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(24, 48, 24, 48));

        pointsLabel = makeLabel("", Palette.HEADING_FONT);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = new HBox();
        top.setAlignment(Pos.CENTER_LEFT);
        top.getChildren().add(makeLabel("Shop", Palette.TITLE_FONT));
        top.getChildren().add(gap);
        top.getChildren().add(pointsLabel);
        layout.setTop(top);

        VBox middle = new VBox(8);
        middle.setPadding(new Insets(16, 0, 16, 0));
        for (Purchasable item : window.getGame().getShop().getItems()) {
            middle.getChildren().add(makeItemRow(item));
        }
        baitLabel = makeLabel("", Palette.BODY_FONT);
        VBox.setMargin(baitLabel, new Insets(8, 0, 0, 8));
        middle.getChildren().add(baitLabel);
        layout.setCenter(middle);

        messageLabel = makeLabel(" ", Palette.BODY_FONT);
        Region bottomGap = new Region();
        HBox.setHgrow(bottomGap, Priority.ALWAYS);
        HBox bottom = new HBox();
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getChildren().add(messageLabel);
        bottom.getChildren().add(bottomGap);
        bottom.getChildren().add(makeBackButton());
        layout.setBottom(bottom);

        getChildren().add(layout);
    }

    private HBox makeItemRow(Purchasable item) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 16, 8, 16));
        row.setBackground(makeBackground(Palette.PANEL));

        Spinner<Integer> amountSpinner = new Spinner<>(1, 99, 1);
        amountSpinner.setPrefWidth(80);
        amountSpinner.setEditable(true);
        Button buyButton = makeButton("Buy");
        buyButton.setOnAction(new BuyHandler(item, amountSpinner));

        row.getChildren().add(makeLabel(item.getName(), Palette.HEADING_FONT));
        row.getChildren().add(makeLabel(item.getPrice() + " points each", Palette.BODY_FONT));
        row.getChildren().add(makeLabel("Amount:", Palette.BODY_FONT));
        row.getChildren().add(amountSpinner);
        row.getChildren().add(buyButton);
        return row;
    }

    private void buy(Purchasable item, int amount) {
        GameState game = window.getGame();
        try {
            game.getShop().buy(game.getPlayer(), item, amount);
            messageLabel.setText("Bought " + amount + " " + item.getName() + ".");
            window.getSounds().play("buy");
        } catch (NotEnoughPointsException e) {
            messageLabel.setText(e.getMessage());
            window.getSounds().play("lost");
        }
        onEnter();
    }

    @Override
    public void onEnter() {
        GameState game = window.getGame();
        pointsLabel.setText("Points: " + game.getPlayer().getPoints());
        Inventory inventory = game.getPlayer().getInventory();
        baitLabel.setText("Your bait:   Normal Bait: unlimited   Blue Bait: " + inventory.getCount(new BlueBait())
                + "   Wormfish: " + inventory.getCount(new WormBait())
                + "   Mega Bait: " + inventory.getCount(new MegaBait())
                + "   Gold Wormfish: " + inventory.getCount(new GoldWormBait()));
    }

    @Override
    public void onExit() {
        messageLabel.setText(" ");
    }

    /**
     * Buys an item when its "Buy" button is clicked. Each row has its own handler
     * so it knows which item and which amount box to use.
     */
    private class BuyHandler implements EventHandler<ActionEvent> {
        private Purchasable item;
        private Spinner<Integer> amountSpinner;

        /**
         * Creates the handler for one row.
         *
         * @param item the item in this row
         * @param amountSpinner the amount box in this row
         */
        public BuyHandler(Purchasable item, Spinner<Integer> amountSpinner) {
            this.item = item;
            this.amountSpinner = amountSpinner;
        }

        @Override
        public void handle(ActionEvent e) {
            int amount = amountSpinner.getValue();
            buy(item, amount);
        }
    }
}
