package fishing.ui;

import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;
import fishing.model.fish.Fish;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/**
 * The card in the middle of the screen that shows the fish you just caught.
 */
public class CatchCard extends ScreenPart {
    private static final int WIDTH = 520;
    private static final int HEIGHT = 300;
    private static final int Y = 130;
    private static final Font NOTE_FONT = Font.font("SansSerif", FontWeight.NORMAL, FontPosture.ITALIC, 14);

    /**
     * Creates the catch card.
     *
     * @param window the game window
     * @param session the fishing session
     */
    public CatchCard(GameWindow window, FishingSession session) {
        super(window, session);
    }

    @Override
    public void draw(GraphicsContext gc, double animTime) {
        if (session.getPhase() != FishingPhase.CAUGHT) {
            return;
        }
        Fish fish = session.getHookedFish();
        int x = (GameWindow.SCREEN_WIDTH - WIDTH) / 2;
        int centerX = x + WIDTH / 2;

        drawBox(gc, x, Y, WIDTH, HEIGHT);
        gc.setFill(Palette.getRarityColor(fish.getRarity()));
        gc.fillRect(x + 12, Y + 12, WIDTH - 24, 126);
        drawPicture(gc, "Fish/" + fish.getImageFile(), centerX - 56, Y + 19, 112, 112);

        gc.setFill(Palette.INK);
        gc.setFont(Palette.BIG_FONT);
        drawCenteredText(gc, fish.getName(), centerX, Y + 176);
        gc.setFont(Palette.HEADING_FONT);
        drawCenteredText(gc, fish.getRarity().getDisplayName(), centerX, Y + 202);
        gc.setFont(Palette.BODY_FONT);
        if (session.getLastPoints() > 0) {
            String points = "+" + session.getLastPoints() + " points";
            if (session.wasLastCatchDoubled()) {
                points += "  (x2 cast bonus)";
            }
            drawCenteredText(gc, points, centerX, Y + 228);
        } else {
            drawCenteredText(gc, session.getMessage(), centerX, Y + 228);
        }
        gc.setFont(NOTE_FONT);
        drawNote(gc, "\"" + fish.getDescription() + "\"", centerX, Y + 254);
        gc.setFont(Palette.SMALL_FONT);
        drawCenteredText(gc, "Click to continue", centerX, Y + 284);

        if (session.isLastCatchNew()) {
            gc.setFill(Color.rgb(255, 80, 80));
            gc.fillRect(x + WIDTH - 90, Y - 14, 76, 32);
            gc.setFill(Color.WHITE);
            gc.setFont(Palette.HEADING_FONT);
            drawCenteredText(gc, "NEW!", x + WIDTH - 52, Y + 9);
        }
        if (session.wasLastCatchDoubled()) {
            gc.setFill(Palette.YELLOW);
            gc.fillRect(x + 14, Y - 14, 170, 32);
            gc.setFill(Palette.INK);
            gc.setFont(Palette.HEADING_FONT);
            drawCenteredText(gc, "x2 CAST BONUS", x + 99, Y + 9);
        }
    }

    /**
     * Draws the fish's description. If it is too wide for the card it is split into two lines.
     *
     * @param gc the graphics context
     * @param text the text
     * @param centerX the middle of the card
     * @param y the baseline of the text
     */
    private void drawNote(GraphicsContext gc, String text, double centerX, double y) {
        if (getTextWidth(gc, text) <= WIDTH - 40) {
            drawCenteredText(gc, text, centerX, y);
            return;
        }
        String[] words = text.split(" ");
        String first = "";
        int next = 0;
        while (next < words.length) {
            String longer = first;
            if (!longer.isEmpty()) {
                longer += " ";
            }
            longer += words[next];
            if (!first.isEmpty() && getTextWidth(gc, longer) > WIDTH - 40) {
                break;
            }
            first = longer;
            next++;
        }
        String second = "";
        for (int i = next; i < words.length; i++) {
            if (!second.isEmpty()) {
                second += " ";
            }
            second += words[i];
        }
        drawCenteredText(gc, first, centerX, y - 8);
        drawCenteredText(gc, second, centerX, y + 9);
    }
}
