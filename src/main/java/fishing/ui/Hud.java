package fishing.ui;

import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;
import fishing.logic.GameState;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * The things around the edge of the lake screen: the points box, the home button,
 * the book, the hourglass timer (time left in the minigame) and the message box at the bottom.
 */
public class Hud extends ScreenPart {
    private static final Rectangle2D POINTS_BOX = new Rectangle2D(724, 16, 220, 64);
    private static final Rectangle2D HOME_BUTTON = new Rectangle2D(670, 22, 48, 48);
    private static final Rectangle2D BOOK_BUTTON = new Rectangle2D(20, 540, 80, 80);

    private String hint = "";

    /**
     * Creates the HUD.
     *
     * @param window the game window
     * @param session the fishing session
     */
    public Hud(GameWindow window, FishingSession session) {
        super(window, session);
    }

    /**
     * Sets a short hint that is shown in the message box until the next cast.
     *
     * @param hint the hint text
     */
    public void setHint(String hint) {
        this.hint = hint;
    }

    /**
     * Checks if a point is on the home button.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return true if the home button was clicked
     */
    public boolean isHomeButton(double x, double y) {
        return HOME_BUTTON.contains(x, y);
    }

    /**
     * Checks if a point is on the book.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return true if the book was clicked
     */
    public boolean isBookButton(double x, double y) {
        return BOOK_BUTTON.contains(x, y);
    }

    @Override
    public void draw(GraphicsContext gc, double animTime) {
        drawPointsBox(gc);
        drawPicture(gc, "ui/home.png", HOME_BUTTON.getMinX(), HOME_BUTTON.getMinY(), HOME_BUTTON.getWidth(), HOME_BUTTON.getHeight());
        if (session.isIdle()) {
            drawBook(gc, animTime);
        }
        if (session.getPhase() == FishingPhase.FIGHTING) {
            drawTimer(gc);
        }
        drawMessage(gc);
    }

    private void drawPointsBox(GraphicsContext gc) {
        GameState game = window.getGame();
        double x = POINTS_BOX.getMinX();
        double y = POINTS_BOX.getMinY();
        drawBox(gc, x, y, POINTS_BOX.getWidth(), POINTS_BOX.getHeight());
        drawPicture(gc, "ui/coin.png", x + 12, y + 10, 44, 44);

        String points = "" + game.getPlayer().getPoints();
        while (points.length() < 3) {
            points = "0" + points;
        }
        gc.setFill(Palette.INK);
        gc.setFont(Palette.BIG_FONT);
        gc.fillText(points, x + 66, y + 45);
        gc.setFont(Palette.SMALL_FONT);
        gc.fillText(game.getClock().getTimeOfDay().getDisplayName(), x + 170, y + 40);
    }

    private void drawBook(GraphicsContext gc, double animTime) {
        double bounce = (int) (Math.sin(animTime * 2.5) * 2);
        double x = BOOK_BUTTON.getMinX();
        double y = BOOK_BUTTON.getMinY();
        drawPicture(gc, "ui/book.png", x, y + bounce, BOOK_BUTTON.getWidth(), BOOK_BUTTON.getHeight());

        GameState game = window.getGame();
        String caught = game.getCollection().getSpeciesCaught() + "/" + game.getCatalog().getFishCount();
        gc.setFill(Palette.INK);
        gc.fillRect(x + 54, y + 2, 40, 20);
        gc.setFill(Color.WHITE);
        gc.setFont(Palette.SMALL_FONT);
        drawCenteredText(gc, caught, x + 74, y + 17);
    }

    private void drawTimer(GraphicsContext gc) {
        drawPicture(gc, "ui/hourglass.png", 630, 572, 52, 52);
        double seconds = session.getMinigame().getTimeLeft();
        if (seconds > 99.99) {
            seconds = 99.99;
        }
        gc.setFill(Color.WHITE);
        gc.setFont(Palette.BIG_FONT);
        int hundredths = (int) (seconds * 100);
        int whole = hundredths / 100;
        int part = hundredths % 100;
        String text = "";
        if (whole < 10) {
            text += "0";
        }
        text += whole + ".";
        if (part < 10) {
            text += "0";
        }
        text += part + "s";
        gc.fillText(text, 686, 612);
    }

    private void drawMessage(GraphicsContext gc) {
        if (!session.isIdle()) {
            hint = "";
        }
        String text = session.getMessage();
        if (!hint.isEmpty()) {
            text = hint;
        }
        if (session.getPhase() == FishingPhase.LOST) {
            text = text + " Click to try again.";
        }

        gc.setFont(Palette.BODY_FONT);
        double width = getTextWidth(gc, text) + 32;
        double x = 365 - width / 2;
        double y = GameWindow.SCREEN_HEIGHT - 58;
        drawBox(gc, x, y, width, 38);
        gc.setFill(Palette.INK);
        gc.fillText(text, x + 16, y + 25);
    }
}
