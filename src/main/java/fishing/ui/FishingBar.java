package fishing.ui;

import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;
import fishing.logic.LineBalanceMinigame;
import fishing.model.Rarity;
import fishing.model.behavior.GhostClone;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * The tall black bar on the right that shows the fishing minigame. The green part is the
 * Catch Zone and the thin bar next to it is the progress bar. The fish is drawn with the
 * picture for its rarity, so the player only finds out which fish it is after catching it.
 */
public class FishingBar extends ScreenPart {
    private static final int TRACK_X = 872;
    private static final int TRACK_Y = 104;
    private static final int TRACK_WIDTH = 60;
    private static final int TRACK_HEIGHT = 516;
    private static final int METER_X = 846;
    private static final int METER_WIDTH = 14;
    private static final int FISH_SIZE = 56;

    /**
     * Creates the fishing bar.
     *
     * @param window the game window
     * @param session the fishing session
     */
    public FishingBar(GameWindow window, FishingSession session) {
        super(window, session);
    }

    @Override
    public void draw(GraphicsContext gc, double animTime) {
        if (session.getPhase() != FishingPhase.FIGHTING) {
            return;
        }
        LineBalanceMinigame game = session.getMinigame();

        gc.setFill(Palette.INK);
        gc.fillRect(TRACK_X, TRACK_Y, TRACK_WIDTH, TRACK_HEIGHT);

        double barTop = toScreenY(game.getBarPosition() + game.getBarSize() / 2);
        double barHeight = game.getBarSize() * TRACK_HEIGHT;
        if (game.isFishInBar()) {
            gc.setFill(Palette.GREEN);
        } else {
            gc.setFill(Palette.ORANGE);
        }
        gc.fillRect(TRACK_X + 6, barTop, TRACK_WIDTH - 12, barHeight);

        String picture = getRarityPicture(game.getFish().getRarity());
        double fishX = TRACK_X + TRACK_WIDTH / 2 - FISH_SIZE / 2;
        for (GhostClone clone : game.getGhostClones()) {
            double position = game.getFishPosition() + clone.getOffset();
            if (position < 0) {
                position = 0;
            }
            if (position > 1) {
                position = 1;
            }
            gc.setGlobalAlpha(clone.getOpacity());
            drawPicture(gc, picture, fishX, toScreenY(position) - FISH_SIZE / 2, FISH_SIZE, FISH_SIZE);
        }
        gc.setGlobalAlpha(game.getFishOpacity());
        drawPicture(gc, picture, fishX, toScreenY(game.getFishPosition()) - FISH_SIZE / 2, FISH_SIZE, FISH_SIZE);
        gc.setGlobalAlpha(1.0);

        double fill = game.getProgress() * TRACK_HEIGHT;
        gc.setFill(Palette.PAPER);
        gc.fillRect(METER_X, TRACK_Y, METER_WIDTH, TRACK_HEIGHT);
        gc.setFill(Palette.GREEN);
        gc.fillRect(METER_X, TRACK_Y + TRACK_HEIGHT - fill, METER_WIDTH, fill);
        gc.setStroke(Palette.INK);
        gc.setLineWidth(2);
        gc.strokeRect(METER_X + 1, TRACK_Y + 1, METER_WIDTH - 2, TRACK_HEIGHT - 2);

        drawShockText(gc, game);
    }

    private void drawShockText(GraphicsContext gc, LineBalanceMinigame game) {
        String text;
        Color color;
        if (!game.canShock()) {
            int tenths = (int) Math.ceil(game.getShockCooldown() * 10);
            text = "Shock " + (tenths / 10) + "." + (tenths % 10) + "s";
            color = Color.rgb(235, 235, 235);
        } else if (game.isFishInBar()) {
            text = "SPACE: SHOCK!";
            color = Color.rgb(130, 255, 150);
        } else {
            text = "SPACE: SHOCK";
            color = Color.rgb(255, 205, 90);
        }
        gc.setFont(Palette.HEADING_FONT);
        double x = METER_X - 16 - getTextWidth(gc, text);
        double y = TRACK_Y + TRACK_HEIGHT / 2;
        gc.setStroke(Palette.INK);
        gc.setLineWidth(4);
        gc.strokeText(text, x, y);
        gc.setFill(color);
        gc.fillText(text, x, y);
    }

    /**
     * Gets the picture used for every fish of a rarity in the minigame.
     *
     * @param rarity the rarity
     * @return the picture's path in the images folder
     */
    private String getRarityPicture(Rarity rarity) {
        if (rarity == Rarity.COMMON) {
            return "FishRarity/CommonFish.png";
        } else if (rarity == Rarity.RARE) {
            return "FishRarity/RareFish.png";
        } else if (rarity == Rarity.SUPER_RARE) {
            return "FishRarity/SRFish.png";
        } else {
            return "FishRarity/SSRFish.png";
        }
    }

    /**
     * Changes a position on the track (0 is the bottom, 1 is the top) into a y coordinate.
     *
     * @param position the position from 0 to 1
     * @return the y coordinate on the screen
     */
    private double toScreenY(double position) {
        return TRACK_Y + (1 - position) * TRACK_HEIGHT;
    }
}
