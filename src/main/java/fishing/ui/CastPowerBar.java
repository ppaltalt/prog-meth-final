package fishing.ui;

import fishing.logic.CastMeter;
import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * The power meter on the left that shows while the mouse is held to cast.
 * The gold part is the cast bonus window. It only shows until a cast uses it,
 * and comes back after the next fish is caught.
 */
public class CastPowerBar extends ScreenPart {
    private static final int X = 40;
    private static final int Y = 190;
    private static final int WIDTH = 30;
    private static final int HEIGHT = 200;

    /**
     * Creates the cast power bar.
     *
     * @param window the game window
     * @param session the fishing session
     */
    public CastPowerBar(GameWindow window, FishingSession session) {
        super(window, session);
    }

    @Override
    public void draw(GraphicsContext gc, double animTime) {
        if (session.getPhase() != FishingPhase.CHARGING) {
            return;
        }
        gc.setFill(Color.rgb(210, 220, 230));
        gc.fillRect(X, Y, WIDTH, HEIGHT);

        if (session.isBonusWindowOpen()) {
            double top = Y + (1 - CastMeter.BONUS_END) * HEIGHT;
            double bottom = Y + (1 - CastMeter.BONUS_START) * HEIGHT;
            gc.setFill(Palette.YELLOW);
            gc.fillRect(X - 7, top, WIDTH + 14, bottom - top);
            gc.setStroke(Palette.INK);
            gc.setLineWidth(2);
            gc.strokeRect(X - 7, top, WIDTH + 14, bottom - top);
            gc.setFont(Palette.HEADING_FONT);
            gc.setLineWidth(3);
            gc.strokeText("BONUS", X + WIDTH + 14, top + 18);
            gc.setFill(Palette.YELLOW);
            gc.fillText("BONUS", X + WIDTH + 14, top + 18);
        }

        gc.setStroke(Palette.INK);
        gc.setLineWidth(2);
        gc.strokeRect(X + 1, Y + 1, WIDTH - 2, HEIGHT - 2);

        CastMeter meter = session.getCastMeter();
        double markerY = Y + HEIGHT - meter.getPower() * HEIGHT;
        gc.setFill(Palette.INK);
        gc.fillRect(X - 8, markerY - 2, WIDTH + 16, 5);
    }
}
