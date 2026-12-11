package fishing.ui;

import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;
import fishing.model.TimeOfDay;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Draws the lake: sky, water, dock, the fisher with the rod, and the line and bobber.
 * When a fish takes the bait it also draws a "!" and a bar showing how long is left to click.
 */
public class LakeScene extends ScreenPart {
    /** Height where the water starts. */
    public static final int WATER_Y = 430;
    private static final int DOCK_Y = 360;
    private static final int DOCK_END = 300;
    private static final int PLAYER_X = 150;
    private static final int HAND_X = 254;
    private static final int HAND_Y = 277;
    private static final int ROD_TIP_X = 420;
    private static final int ROD_TIP_Y = 160;
    private static final int BOBBER_X = 600;
    private static final Font ALERT_FONT = Font.font("SansSerif", FontWeight.BOLD, 44);

    /**
     * Creates the lake scene.
     *
     * @param window the game window
     * @param session the fishing session
     */
    public LakeScene(GameWindow window, FishingSession session) {
        super(window, session);
    }

    @Override
    public void draw(GraphicsContext gc, double animTime) {
        TimeOfDay time = window.getGame().getClock().getTimeOfDay();
        drawSky(gc, time);
        drawWater(gc, time, animTime);
        drawDock(gc);
        drawFisher(gc);

        FishingPhase phase = session.getPhase();
        if (phase == FishingPhase.WAITING || phase == FishingPhase.BITE || phase == FishingPhase.FIGHTING) {
            drawLineAndBobber(gc, animTime);
        }
    }

    private void drawSky(GraphicsContext gc, TimeOfDay time) {
        gc.setFill(Palette.getSkyColor(time));
        gc.fillRect(0, 0, GameWindow.SCREEN_WIDTH, WATER_Y);

        if (time == TimeOfDay.NIGHT) {
            gc.setFill(Color.WHITE);
            for (int i = 0; i < 40; i++) {
                int x = (i * 137) % GameWindow.SCREEN_WIDTH;
                int y = (i * 71) % (WATER_Y - 60);
                gc.fillRect(x, y, 2, 2);
            }
            gc.setFill(Color.rgb(240, 240, 220));
            gc.fillOval(560, 70, 60, 60);
        } else if (time == TimeOfDay.DAY) {
            gc.setFill(Color.rgb(255, 225, 80));
            gc.fillOval(560, 70, 70, 70);
        } else {
            gc.setFill(Color.rgb(255, 150, 70));
            gc.fillOval(560, WATER_Y - 160, 100, 100);
        }
    }

    private void drawWater(GraphicsContext gc, TimeOfDay time, double animTime) {
        gc.setFill(Palette.getWaterColor(time));
        gc.fillRect(0, WATER_Y, GameWindow.SCREEN_WIDTH, GameWindow.SCREEN_HEIGHT - WATER_Y);
        gc.setFill(Color.rgb(40, 150, 240));
        gc.fillRect(0, WATER_Y - 3, GameWindow.SCREEN_WIDTH, 6);

        gc.setStroke(Color.rgb(120, 170, 220));
        gc.setLineWidth(1);
        int offset = (int) (animTime * 20) % 140;
        for (int row = 1; row < 6; row++) {
            double y = WATER_Y + row * 34 + 0.5;
            for (int x = -140 + offset + row * 30; x < GameWindow.SCREEN_WIDTH; x += 140) {
                gc.strokeLine(x, y, x + 30, y);
            }
        }
    }

    private void drawDock(GraphicsContext gc) {
        gc.setFill(Color.rgb(120, 80, 45));
        for (int x = 30; x < DOCK_END; x += 80) {
            gc.fillRect(x, DOCK_Y + 24, 16, 100);
        }
        gc.setFill(Color.rgb(150, 100, 60));
        gc.fillRect(0, DOCK_Y, DOCK_END, 24);
        gc.setStroke(Palette.INK);
        gc.setLineWidth(3);
        gc.strokeRect(-5, DOCK_Y + 1.5, DOCK_END + 3.5, 21);
    }

    private int getRodTipY() {
        if (session.getPhase() == FishingPhase.FIGHTING || session.getPhase() == FishingPhase.BITE) {
            return ROD_TIP_Y + 45;
        }
        return ROD_TIP_Y;
    }

    private void drawFisher(GraphicsContext gc) {
        drawPicture(gc, "player.png", PLAYER_X, DOCK_Y - 175, 120, 180);

        int tipY = getRodTipY();
        gc.setStroke(Palette.INK);
        gc.setLineWidth(7);
        gc.strokeLine(HAND_X, HAND_Y, ROD_TIP_X, tipY);
        gc.setStroke(Color.rgb(150, 150, 155));
        gc.setLineWidth(3);
        gc.strokeLine(HAND_X, HAND_Y, ROD_TIP_X, tipY);
    }

    private void drawLineAndBobber(GraphicsContext gc, double animTime) {
        FishingPhase phase = session.getPhase();
        int bobberY = WATER_Y + 4 + (int) (Math.sin(animTime * 3) * 3);
        if (phase == FishingPhase.FIGHTING || phase == FishingPhase.BITE) {
            bobberY += 12;
        }

        gc.setStroke(Color.rgb(30, 30, 30));
        gc.setLineWidth(1);
        gc.strokeLine(ROD_TIP_X, getRodTipY(), BOBBER_X, bobberY - 30);
        drawPicture(gc, "ui/bobber.png", BOBBER_X - 22, bobberY - 34, 44, 58);

        if (phase == FishingPhase.BITE) {
            drawBiteAlert(gc, bobberY);
        }
    }

    private void drawBiteAlert(GraphicsContext gc, int bobberY) {
        gc.setStroke(Color.rgb(255, 255, 255, 0.7));
        gc.setLineWidth(3);
        gc.strokeOval(BOBBER_X - 40, bobberY - 10, 80, 26);

        gc.setFont(ALERT_FONT);
        gc.setLineWidth(4);
        gc.setStroke(Palette.INK);
        gc.strokeText("!", BOBBER_X - 7, bobberY - 44);
        gc.setFill(Palette.YELLOW);
        gc.fillText("!", BOBBER_X - 7, bobberY - 44);

        double share = session.getHookTimeLeft() / session.getHookedFish().getRarity().getHookWindow();
        double barY = bobberY - 108;
        gc.setFill(Palette.PAPER);
        gc.fillRect(BOBBER_X - 34, barY, 68, 12);
        gc.setFill(Palette.ORANGE);
        gc.fillRect(BOBBER_X - 34, barY, 68 * share, 12);
        gc.setStroke(Palette.INK);
        gc.setLineWidth(2);
        gc.strokeRect(BOBBER_X - 34, barY, 68, 12);
    }
}
