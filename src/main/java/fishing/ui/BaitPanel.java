package fishing.ui;

import fishing.logic.FishingSession;
import fishing.model.Player;
import fishing.model.bait.Bait;
import fishing.model.bait.BlueBait;
import fishing.model.bait.GoldWormBait;
import fishing.model.bait.MegaBait;
import fishing.model.bait.NormalBait;
import fishing.model.bait.WormBait;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * The box in the top left with the five bait slots and the + button for the shop.
 * It is locked while the line is in the water.
 */
public class BaitPanel extends ScreenPart {
    private static final Rectangle2D PANEL = new Rectangle2D(16, 16, 400, 132);
    private static final Rectangle2D PLUS_BUTTON = new Rectangle2D(198, 106, 36, 36);
    private static final int SLOT_SIZE = 64;

    private Bait[] baits = {new NormalBait(), new BlueBait(), new WormBait(), new MegaBait(), new GoldWormBait()};
    private String[] icons = {"ui/bait_normal.png", "ui/bait_rare.png", "Fish/15.png", "ui/bait_super.png", "Fish/22.png"};

    /**
     * Creates the bait panel.
     *
     * @param window the game window
     * @param session the fishing session
     */
    public BaitPanel(GameWindow window, FishingSession session) {
        super(window, session);
    }

    /**
     * Checks if a point is on the + button.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return true if the + button was clicked
     */
    public boolean isPlusButton(double x, double y) {
        return PLUS_BUTTON.contains(x, y);
    }

    /**
     * Gets the bait in the slot under a point.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return the bait, or null if the point isn't on a slot
     */
    public Bait getBaitAt(double x, double y) {
        for (int i = 0; i < baits.length; i++) {
            if (getSlot(i).contains(x, y)) {
                return baits[i];
            }
        }
        return null;
    }

    private Rectangle2D getSlot(int i) {
        double gap = (PANEL.getWidth() - baits.length * SLOT_SIZE) / (baits.length + 1);
        double x = PANEL.getMinX() + gap + i * (SLOT_SIZE + gap);
        return new Rectangle2D(x, PANEL.getMinY() + 14, SLOT_SIZE, SLOT_SIZE);
    }

    @Override
    public void draw(GraphicsContext gc, double animTime) {
        drawBox(gc, PANEL.getMinX(), PANEL.getMinY(), PANEL.getWidth(), PANEL.getHeight());
        Player player = window.getGame().getPlayer();

        for (int i = 0; i < baits.length; i++) {
            Rectangle2D slot = getSlot(i);
            boolean selected = baits[i].getName().equals(player.getEquippedBait().getName());
            int count = player.getInventory().getCount(baits[i]);
            boolean owned = baits[i].isUnlimited() || count > 0;
            drawSlot(gc, slot, icons[i], selected, owned);

            String text;
            if (baits[i].isUnlimited()) {
                text = "Free";
            } else {
                text = "x" + count;
            }
            gc.setFill(Palette.INK);
            gc.fillRect(slot.getMaxX() - 22, slot.getMaxY() - 16, 32, 20);
            gc.setFill(Color.WHITE);
            gc.setFont(Palette.SMALL_FONT);
            drawCenteredText(gc, text, slot.getMaxX() - 6, slot.getMaxY() - 1);
        }

        if (session.isIdle()) {
            drawPicture(gc, "ui/plus.png", PLUS_BUTTON.getMinX(), PLUS_BUTTON.getMinY(), PLUS_BUTTON.getWidth(), PLUS_BUTTON.getHeight());
        } else {
            gc.setFill(Color.rgb(60, 60, 70));
            gc.fillRect(PANEL.getMinX(), PANEL.getMinY() + 96, PANEL.getWidth(), PANEL.getHeight() - 96);
            gc.setFill(Color.WHITE);
            gc.setFont(Palette.HEADING_FONT);
            drawCenteredText(gc, "Locked while fishing", PANEL.getMinX() + PANEL.getWidth() / 2, PANEL.getMinY() + 122);
        }
    }

    private void drawSlot(GraphicsContext gc, Rectangle2D slot, String icon, boolean selected, boolean owned) {
        if (selected) {
            gc.setFill(Color.rgb(255, 240, 180));
        } else {
            gc.setFill(Color.WHITE);
        }
        gc.fillOval(slot.getMinX(), slot.getMinY(), SLOT_SIZE, SLOT_SIZE);
        if (!owned) {
            gc.setGlobalAlpha(0.3);
        }
        drawPicture(gc, icon, slot.getMinX() + 8, slot.getMinY() + 8, SLOT_SIZE - 16, SLOT_SIZE - 16);
        gc.setGlobalAlpha(1.0);

        double thickness = 3;
        if (selected) {
            gc.setStroke(Palette.YELLOW);
            thickness = 5;
        } else {
            gc.setStroke(Palette.INK);
        }
        gc.setLineWidth(thickness);
        double half = thickness / 2;
        gc.strokeOval(slot.getMinX() + half, slot.getMinY() + half, SLOT_SIZE - thickness, SLOT_SIZE - thickness);
    }
}
