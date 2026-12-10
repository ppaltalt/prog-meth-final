package fishing.ui;

import fishing.logic.CastMeter;
import fishing.logic.FishingEventListener;
import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;
import fishing.logic.GameState;
import fishing.logic.LineBalanceMinigame;
import fishing.model.CatchReward;
import fishing.model.TimeOfDay;
import fishing.model.bait.Bait;
import fishing.model.bait.BlueBait;
import fishing.model.bait.GoldWormBait;
import fishing.model.bait.MegaBait;
import fishing.model.bait.NormalBait;
import fishing.model.bait.WormBait;
import fishing.model.behavior.GhostClone;
import fishing.model.fish.Fish;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * The lake. Draws the hand-drawn style scene (bait panel, points box, fisher on the dock,
 * bobber, cast meter, collection book and fight timer), and passes mouse clicks and SPACE
 * presses to the {@link FishingSession}, which holds all the rules.
 */
public class FishingScreen extends GameScreen {

    private static final int FRAME_MILLIS = 16;
    private static final double MAX_FRAME_SECONDS = 0.05;
    private static final double JOLT_SHAKE_THRESHOLD = 0.08;
    private static final double SHAKE_SECONDS = 0.25;

    private static final int WATER_TOP = 430;
    private static final int DOCK_TOP = 360;
    private static final int DOCK_RIGHT = 300;
    private static final int PLAYER_LEFT = 150;
    private static final Point PLAYER_HAND_IN_IMAGE = new Point(104, 92);
    private static final Point ROD_HAND = new Point(PLAYER_LEFT + PLAYER_HAND_IN_IMAGE.x,
            DOCK_TOP - 175 + PLAYER_HAND_IN_IMAGE.y);
    private static final Point ROD_TIP = new Point(420, 160);
    private static final Point ROD_TIP_BENT = new Point(410, 205);

    private static final int OUTLINE = 4;
    private static final Rectangle BAIT_PANEL = new Rectangle(16, 16, 420, 132);
    private static final Rectangle CURRENT_BAIT_BOX = new Rectangle(16, 16, 88, 88);
    private static final int SLOT_SIZE = 60;
    private static final int SLOT_TOP = 30;
    private static final Rectangle PLUS_BUTTON = new Rectangle(392, 100, 34, 34);
    private static final Rectangle POINTS_BOX = new Rectangle(724, 16, 220, 64);
    private static final Rectangle HOME_BUTTON = new Rectangle(670, 22, 48, 48);
    private static final Rectangle BOOK_BUTTON = new Rectangle(20, 540, 80, 80);
    private static final Rectangle TIMER_AREA = new Rectangle(630, 572, 200, 56);

    private Rectangle catchContinueButtonBounds() {
        Rectangle card = catchCardBounds();
        return new Rectangle(card.x + (card.width - 160) / 2, card.y + card.height - 56, 160, 40);
    }

    private Rectangle catchCardBounds() {
        return new Rectangle((getWidth() - 520) / 2, 130, 520, 320);
    }

    private static final int TRACK_X = 872;
    private static final int TRACK_Y = 104;
    private static final int TRACK_WIDTH = 60;
    private static final int TRACK_HEIGHT = 516;
    private static final int METER_X = 846;
    private static final int METER_WIDTH = 14;
    private static final int BOBBER_X = 600;
    private static final int RARITY_SPRITE_SIZE = 56;
    private static final Font EXCLAIM_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 44);
    private static final Font COUNT_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 13);

    /** The bait slots, left to right. */
    private static final List<Bait> SLOT_BAITS = List.of(
            new NormalBait(), new BlueBait(), new WormBait(), new MegaBait(), new GoldWormBait());
    private static final String[] SLOT_ICONS = {
        "ui/bait_normal.png", "ui/bait_rare.png", "fish/15.png",
        "ui/bait_super.png", "fish/22.png"
    };

    private final FishingSession session;
    private final Timer timer;
    private long lastFrameNanos;
    private double animationTime;
    private double shakeTimeLeft;
    private String hint = "";

    /**
     * @param window the game window
     */
    public FishingScreen(GameWindow window) {
        super(window);
        session = new FishingSession(window.getGameState());
        session.addListener(new SoundEffects());
        setLayout(null);
        setFocusable(true);
        bindKeys();
        MouseHandler mouse = new MouseHandler();
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        timer = new Timer(FRAME_MILLIS, event -> tick());
    }

    private void bindKeys() {
        InputMap inputs = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = getActionMap();
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), "spaceDown");
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), "spaceUp");
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "menu");
        actions.put("spaceDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (isShowing()) {
                    session.pressSpace();
                }
            }
        });
        actions.put("spaceUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (isShowing()) {
                    session.releaseSpace();
                }
            }
        });
        actions.put("menu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (isShowing()) {
                    window.showScreen(GameWindow.MENU);
                }
            }
        });
    }

    @Override
    public void onEnter() {
        super.onEnter();
        session.reset();
        lastFrameNanos = System.nanoTime();
        timer.start();
        requestFocusInWindow();
    }

    @Override
    public void onExit() {
        timer.stop();
        session.reset();
        session.releaseSpace();
        session.releaseMouse();
    }

    @Override
    protected void refresh() {
        repaint();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(MAX_FRAME_SECONDS, (now - lastFrameNanos) / 1_000_000_000.0);
        lastFrameNanos = now;
        animationTime += dt;
        session.update(dt);

        LineBalanceMinigame minigame = session.getMinigame();
        if (session.getPhase() == FishingPhase.FIGHTING && minigame != null
                && Math.abs(minigame.getLastFishMove()) > JOLT_SHAKE_THRESHOLD) {
            shakeTimeLeft = SHAKE_SECONDS;
        }
        if (shakeTimeLeft > 0) {
            shakeTimeLeft -= dt;
        }
        repaint();
    }

    /** @return true while no cast is under way, so bait can be changed and the book is shown */
    private boolean isIdle() {
        FishingPhase phase = session.getPhase();
        return phase == FishingPhase.READY || phase == FishingPhase.CAUGHT || phase == FishingPhase.LOST;
    }

    private int countOf(Bait bait) {
        return window.getGameState().getPlayer().getInventory().getCount(bait);
    }

    private static Rectangle slotBounds(int index) {
        int count = SLOT_BAITS.size();
        int gap = (BAIT_PANEL.width - count * SLOT_SIZE) / (count + 1);
        return new Rectangle(BAIT_PANEL.x + gap + index * (SLOT_SIZE + gap), BAIT_PANEL.y + SLOT_TOP - 16,
                SLOT_SIZE, SLOT_SIZE);
    }

    // ---------------------------------------------------------------- clicks

    private void onClick(Point point) {
        if (HOME_BUTTON.contains(point)) {
            window.showScreen(GameWindow.MENU);
            return;
        }
        if (!isIdle()) {
            return;
        }
        if (session.getPhase() == FishingPhase.CAUGHT) {
            if (catchContinueButtonBounds().contains(point)) {
                session.confirmCatch();
            }
            return;
        }
        if (BOOK_BUTTON.contains(point)) {
            window.showScreen(GameWindow.COLLECTION);
        } else if (PLUS_BUTTON.contains(point)) {
            window.showScreen(GameWindow.SHOP);
        } else {
            for (int i = 0; i < SLOT_BAITS.size(); i++) {
                if (slotBounds(i).contains(point)) {
                    equip(SLOT_BAITS.get(i));
                }
            }
        }
        repaint();
    }

    private void equip(Bait bait) {
        try {
            window.getGameState().getPlayer().equipBait(bait);
            hint = bait.getName() + " is on the hook.";
        } catch (IllegalStateException e) {
            hint = e.getMessage() + ". Press + to buy some.";
        }
    }

    private boolean isClickable(Point point) {
        if (HOME_BUTTON.contains(point)) {
            return true;
        }
        if (!isIdle()) {
            return false;
        }
        if (session.getPhase() == FishingPhase.CAUGHT) {
            return catchContinueButtonBounds().contains(point);
        }
        if (BOOK_BUTTON.contains(point) || PLUS_BUTTON.contains(point)) {
            return true;
        }
        for (int i = 0; i < SLOT_BAITS.size(); i++) {
            if (slotBounds(i).contains(point)) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        Graphics2D scene = (Graphics2D) g2.create();
        if (shakeTimeLeft > 0) {
            scene.translate(Math.sin(animationTime * 90) * 4, Math.cos(animationTime * 70) * 3);
        }
        TimeOfDay time = window.getGameState().getClock().getTimeOfDay();
        drawBackground(scene, time);
        drawDock(scene);
        drawFisher(scene);
        switch (session.getPhase()) {
            case CHARGING:
                drawCastMeter(scene);
                break;
            case WAITING:
            case BITE:
            case FIGHTING:
                drawLineAndBobber(scene);
                break;
            default: // READY, CAUGHT and LOST: just the lake
                break;
        }
        scene.dispose();

        drawBaitPanel(g2);
        drawPointsBox(g2, time);
        drawIconButton(g2, "ui/home.png", HOME_BUTTON);
        if (isIdle()) {
            drawBook(g2);
        }
        if (session.getPhase() == FishingPhase.FIGHTING) {
            drawTimer(g2);
            drawMinigame(g2);
        }
        if (session.getPhase() == FishingPhase.CAUGHT) {
            drawCatchCard(g2);
        }
        drawMessage(g2);
        g2.dispose();
    }

    private void drawBackground(Graphics2D g2, TimeOfDay time) {
        int width = getWidth();
        int height = getHeight();
        Color sky = Palette.skyColor(time);
        g2.setPaint(new GradientPaint(0, 0, sky, 0, WATER_TOP, sky.brighter()));
        g2.fillRect(-10, -10, width + 20, WATER_TOP + 20);
        drawSunOrMoon(g2, time);

        Color water = Palette.waterColor(time);
        Path2D surface = wave(WATER_TOP, 7, 0);
        Path2D body = new Path2D.Double(surface);
        body.lineTo(width + 10, height + 10);
        body.lineTo(-10, height + 10);
        body.closePath();
        g2.setPaint(new GradientPaint(0, WATER_TOP, water, 0, height, water.darker()));
        g2.fill(body);

        g2.setColor(new Color(255, 255, 255, 45));
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int row = 1; row < 6; row++) {
            int y = WATER_TOP + row * 34;
            int offset = (int) ((animationTime * 20 + row * 57) % 140);
            for (int x = -140 + offset; x < width; x += 140) {
                g2.drawArc(x, y, 30, 10, 0, 180);
            }
        }
        g2.setColor(new Color(40, 150, 240));
        g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(surface);
    }

    /** A wavy line across the screen at height y, like the sketch's water line. */
    private Path2D wave(int y, double amplitude, double phase) {
        Path2D path = new Path2D.Double();
        path.moveTo(-10, y);
        for (int x = -10; x <= getWidth() + 10; x += 8) {
            path.lineTo(x, y + Math.sin(x / 38.0 + animationTime * 1.6 + phase) * amplitude);
        }
        return path;
    }

    private void drawSunOrMoon(Graphics2D g2, TimeOfDay time) {
        g2.setStroke(new BasicStroke(OUTLINE));
        switch (time) {
            case DAY:
                g2.setColor(new Color(255, 225, 80));
                g2.fillOval(560, 70, 70, 70);
                g2.setColor(Palette.INK);
                g2.drawOval(560, 70, 70, 70);
                break;
            case AFTERNOON:
                g2.setColor(new Color(255, 150, 70));
                g2.fillOval(560, WATER_TOP - 60, 100, 100);
                break;
            case NIGHT:
                g2.setColor(new Color(255, 255, 255, 180));
                for (int i = 0; i < 40; i++) {
                    g2.fillOval((i * 137) % getWidth(), (i * 71) % (WATER_TOP - 60), 2, 2);
                }
                g2.setColor(new Color(240, 240, 220));
                g2.fillOval(560, 70, 60, 60);
                g2.setColor(Palette.skyColor(time));
                g2.fillOval(578, 62, 56, 56);
        }
    }

    private void drawDock(Graphics2D g2) {
        g2.setColor(new Color(150, 100, 60));
        g2.fillRect(-10, DOCK_TOP, DOCK_RIGHT + 10, 24);
        g2.setColor(new Color(120, 80, 45));
        for (int x = 30; x < DOCK_RIGHT; x += 80) {
            g2.fillRect(x, DOCK_TOP + 24, 16, WATER_TOP + 30 - DOCK_TOP);
        }
        g2.setColor(Palette.INK);
        g2.setStroke(new BasicStroke(OUTLINE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(-10, DOCK_TOP, DOCK_RIGHT, DOCK_TOP);
        g2.drawLine(-10, DOCK_TOP + 24, DOCK_RIGHT, DOCK_TOP + 24);
        g2.drawLine(DOCK_RIGHT, DOCK_TOP, DOCK_RIGHT, DOCK_TOP + 24);
        for (int x = 30; x < DOCK_RIGHT; x += 80) {
            g2.drawRect(x, DOCK_TOP + 24, 16, WATER_TOP + 30 - DOCK_TOP);
        }
    }

    private void drawFisher(Graphics2D g2) {
        BufferedImage image = window.getImages().get("player.png");
        if (image != null) {
            g2.drawImage(image, PLAYER_LEFT, DOCK_TOP - 175, 120, 180, null);
        } else {
            g2.setColor(new Color(245, 140, 40));
            g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = PLAYER_LEFT + 48;
            g2.drawLine(x, DOCK_TOP, x, DOCK_TOP - 55);
            g2.drawLine(x, DOCK_TOP - 90, x, DOCK_TOP - 55);
            g2.drawLine(x, DOCK_TOP - 80, ROD_HAND.x, ROD_HAND.y);
            g2.drawOval(x - 20, DOCK_TOP - 140, 40, 40);
        }
        Point tip = rodTip();
        g2.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Palette.INK);
        drawRod(g2, tip);
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(150, 150, 155));
        drawRod(g2, tip);
    }

    private void drawRod(Graphics2D g2, Point tip) {
        if (session.getPhase() == FishingPhase.FIGHTING) {
            g2.draw(new QuadCurve2D.Double(ROD_HAND.x, ROD_HAND.y, ROD_HAND.x + 70, ROD_HAND.y - 120, tip.x, tip.y));
        } else {
            g2.drawLine(ROD_HAND.x, ROD_HAND.y, tip.x, tip.y);
        }
    }

    private Point rodTip() {
        return session.getPhase() == FishingPhase.FIGHTING ? ROD_TIP_BENT : ROD_TIP;
    }

    private void drawCastMeter(Graphics2D g2) {
        int x = 40;
        int y = 190;
        int width = 30;
        int height = 200;
        g2.setColor(new Color(210, 220, 230));
        g2.fillRect(x, y, width, height);
        if (session.isCastBonusWindowOpen()) {
            int bonusTop = y + (int) ((1 - CastMeter.BONUS_WINDOW_END) * height);
            int bonusBottom = y + (int) ((1 - CastMeter.BONUS_WINDOW_START) * height);
            g2.setColor(new Color(255, 215, 70, 240));
            g2.fillRect(x - 7, bonusTop, width + 14, Math.max(8, bonusBottom - bonusTop));
            g2.setColor(Palette.INK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(x - 7, bonusTop, width + 14, Math.max(8, bonusBottom - bonusTop));
            drawOutlinedText(g2, "BONUS", Palette.SMALL_FONT.deriveFont(Font.BOLD, 13f),
                    x + width + 14, bonusTop + 12, new Color(255, 225, 90));
        }
        g2.setColor(Palette.INK);
        g2.setStroke(new BasicStroke(OUTLINE));
        g2.drawRoundRect(x, y, width, height, 6, 6);

        int markerY = y + height - (int) (session.getCastMeter().getPower() * height);
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x - 8, markerY, x + width + 8, markerY);
    }

    private void drawLineAndBobber(Graphics2D g2) {
        FishingPhase phase = session.getPhase();
        boolean taut = phase == FishingPhase.FIGHTING;
        int bobberX = BOBBER_X;
        int bobberY = WATER_TOP + 4 + (int) (Math.sin(animationTime * 3) * 3);
        if (session.isNibbling()) {
            bobberY += (int) (Math.sin(animationTime * 60) * 4);
        }
        if (phase == FishingPhase.BITE || taut) {
            bobberY += 12;
        }

        Point tip = rodTip();
        g2.setColor(new Color(30, 30, 30, 200));
        g2.setStroke(new BasicStroke(2f));
        if (taut) {
            g2.drawLine(tip.x, tip.y, bobberX, bobberY - 32);
        } else {
            g2.draw(new QuadCurve2D.Double(tip.x, tip.y, (tip.x + bobberX) / 2.0, bobberY - 40,
                    bobberX, bobberY - 32));
        }
        BufferedImage bobber = window.getImages().get("ui/bobber.png");
        if (bobber != null) {
            g2.drawImage(bobber, bobberX - 22, bobberY - 34, 44, 58, null);
        } else {
            g2.setColor(new Color(220, 40, 40));
            g2.fillOval(bobberX - 12, bobberY - 12, 24, 24);
        }

        if (phase == FishingPhase.BITE) {
            drawBiteAlert(g2, bobberX, bobberY);
        }
    }

    private void drawBiteAlert(Graphics2D g2, int bobberX, int bobberY) {
        Fish fish = session.getHookedFish();
        int splash = 26 + fish.getRarity().ordinal() * 14;
        g2.setColor(new Color(255, 255, 255, 170));
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(bobberX - splash, bobberY + 4 - splash / 3, splash * 2, splash * 2 / 3);

        drawOutlinedText(g2, "!", EXCLAIM_FONT, bobberX - 7, bobberY - 40, new Color(255, 220, 50));

        double share = session.getHookTimeLeft() / fish.getRarity().getHookWindowSeconds();
        g2.setColor(Palette.PAPER);
        g2.fillRoundRect(bobberX - 34, bobberY - 104, 68, 12, 12, 12);
        g2.setColor(new Color(255, 190, 40));
        g2.fillRoundRect(bobberX - 34, bobberY - 104, (int) (68 * share), 12, 12, 12);
        g2.setColor(Palette.INK);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(bobberX - 34, bobberY - 104, 68, 12, 12, 12);
    }

    // ---------------------------------------------------------------- HUD

    private void drawPaperBox(Graphics2D g2, Rectangle box, int corner) {
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillRoundRect(box.x + 4, box.y + 5, box.width, box.height, corner, corner);
        g2.setColor(Palette.PAPER);
        g2.fillRoundRect(box.x, box.y, box.width, box.height, corner, corner);
        g2.setColor(Palette.INK);
        g2.setStroke(new BasicStroke(OUTLINE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(box.x, box.y, box.width, box.height, corner, corner);
    }

    private void drawBaitPanel(Graphics2D g2) {
        if (!isIdle()) {
            drawCurrentBait(g2);
            return;
        }
        drawPaperBox(g2, BAIT_PANEL, 18);
        Bait equipped = window.getGameState().getPlayer().getEquippedBait();
        for (int i = 0; i < SLOT_BAITS.size(); i++) {
            Bait bait = SLOT_BAITS.get(i);
            Rectangle slot = slotBounds(i);
            boolean owned = bait.isUnlimited() || countOf(bait) > 0;
            boolean selected = bait.equals(equipped);

            g2.setColor(selected ? new Color(255, 240, 180) : Color.WHITE);
            g2.fillOval(slot.x, slot.y, slot.width, slot.height);
            drawBaitIcon(g2, bait, slot.x + 6, slot.y + 6, slot.width - 12, slot.height - 12, owned ? 1f : 0.3f);
            g2.setColor(selected ? Palette.SELECTED : Palette.INK);
            g2.setStroke(new BasicStroke(selected ? 6 : OUTLINE));
            g2.drawOval(slot.x, slot.y, slot.width, slot.height);
            if (selected) {
                g2.setColor(Palette.INK);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(slot.x - 3, slot.y - 3, slot.width + 6, slot.height + 6);
            }

            String count = bait.isUnlimited() ? "∞" : "x" + countOf(bait);
            drawBadge(g2, count, slot.x + slot.width - 6, slot.y + slot.height - 6);
        }
        drawIconButton(g2, "ui/plus.png", PLUS_BUTTON);
    }

    /** While fishing, the top-left corner only shows the bait that is on the hook. */
    private void drawCurrentBait(Graphics2D g2) {
        Bait equipped = window.getGameState().getPlayer().getEquippedBait();
        drawPaperBox(g2, CURRENT_BAIT_BOX, 18);
        int iconSize = CURRENT_BAIT_BOX.width - 24;
        drawBaitIcon(g2, equipped, CURRENT_BAIT_BOX.x + 12, CURRENT_BAIT_BOX.y + 10, iconSize, iconSize, 1f);
        String count = equipped.isUnlimited() ? "∞" : "x" + countOf(equipped);
        drawBadge(g2, count, CURRENT_BAIT_BOX.x + CURRENT_BAIT_BOX.width - 8,
                CURRENT_BAIT_BOX.y + CURRENT_BAIT_BOX.height - 8);
    }

    private void drawBaitIcon(Graphics2D g2, Bait bait, int x, int y, int width, int height, float opacity) {
        BufferedImage icon = window.getImages().get(iconFor(bait));
        if (icon == null) {
            return;
        }
        Graphics2D iconGraphics = (Graphics2D) g2.create();
        iconGraphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        iconGraphics.drawImage(icon, x, y, width, height, null);
        iconGraphics.dispose();
    }

    private static String iconFor(Bait bait) {
        int index = SLOT_BAITS.indexOf(bait);
        return index >= 0 ? SLOT_ICONS[index] : SLOT_ICONS[0];
    }

    private void drawBadge(Graphics2D g2, String text, int centerX, int centerY) {
        g2.setFont(COUNT_FONT);
        int width = Math.max(22, g2.getFontMetrics().stringWidth(text) + 10);
        g2.setColor(Palette.INK);
        g2.fillRoundRect(centerX - width / 2, centerY - 10, width, 20, 20, 20);
        g2.setColor(Color.WHITE);
        drawCentered(g2, text, centerX, centerY + 5);
    }

    private void drawIconButton(Graphics2D g2, String imagePath, Rectangle bounds) {
        BufferedImage icon = window.getImages().get(imagePath);
        if (icon != null) {
            g2.drawImage(icon, bounds.x, bounds.y, bounds.width, bounds.height, null);
        } else {
            g2.setColor(Palette.INK);
            g2.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    private void drawPointsBox(Graphics2D g2, TimeOfDay time) {
        drawPaperBox(g2, POINTS_BOX, 14);
        drawIconButton(g2, "ui/coin.png", new Rectangle(POINTS_BOX.x + 12, POINTS_BOX.y + 10, 44, 44));
        g2.setColor(Palette.INK);
        g2.setFont(Palette.COUNTER_FONT);
        String points = String.format("%03d", window.getGameState().getPlayer().getPoints());
        g2.drawString(points, POINTS_BOX.x + 68, POINTS_BOX.y + 45);
        g2.setFont(Palette.SMALL_FONT.deriveFont(Font.BOLD, 15f));
        String timeName = time.getDisplayName();
        g2.drawString(timeName, POINTS_BOX.x + POINTS_BOX.width - 14 - g2.getFontMetrics().stringWidth(timeName),
                POINTS_BOX.y + 40);
    }

    private void drawBook(Graphics2D g2) {
        double bounce = Math.sin(animationTime * 2.5) * 2;
        Rectangle box = new Rectangle(BOOK_BUTTON.x, (int) (BOOK_BUTTON.y + bounce), BOOK_BUTTON.width,
                BOOK_BUTTON.height);
        drawIconButton(g2, "ui/book.png", box);
        GameState state = window.getGameState();
        String caught = state.getCollection().getSpeciesCaught() + "/" + state.getCatalog().getCollectibleCount();
        drawBadge(g2, caught, BOOK_BUTTON.x + BOOK_BUTTON.width - 8, BOOK_BUTTON.y + 12);
    }

    private void drawTimer(Graphics2D g2) {
        if (session.getMinigame() == null) {
            return;
        }
        drawIconButton(g2, "ui/hourglass.png", new Rectangle(TIMER_AREA.x, TIMER_AREA.y, 52, 52));
        String text = String.format("%05.2fs",
                Math.max(0, Math.min(99.99, session.getMinigame().getTimeLeft())));
        drawOutlinedText(g2, text, Palette.COUNTER_FONT, TIMER_AREA.x + 54, TIMER_AREA.y + 42, Color.WHITE);
    }

    private void drawMinigame(Graphics2D g2) {
        LineBalanceMinigame minigame = session.getMinigame();

        g2.setColor(Palette.INK);
        g2.fillRoundRect(TRACK_X, TRACK_Y, TRACK_WIDTH, TRACK_HEIGHT, 18, 18);
        g2.setColor(new Color(255, 255, 255, 60));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(TRACK_X + 3, TRACK_Y + 3, TRACK_WIDTH - 6, TRACK_HEIGHT - 6, 14, 14);

        int barTop = toTrackY(minigame.getBarPosition() + minigame.getBarSize() / 2);
        int barHeight = (int) (minigame.getBarSize() * TRACK_HEIGHT);
        Color zone = minigame.isFishInBar() ? Palette.ZONE : new Color(245, 165, 50);
        g2.setColor(zone);
        g2.fillRoundRect(TRACK_X + 6, barTop, TRACK_WIDTH - 12, barHeight, 10, 10);
        g2.setColor(zone.darker());
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(TRACK_X + 6, barTop, TRACK_WIDTH - 12, barHeight, 10, 10);

        int fishX = TRACK_X + TRACK_WIDTH / 2;
        for (GhostClone clone : minigame.getGhostClones()) {
            double ghostPosition = Math.max(0, Math.min(1, minigame.getFishPosition() + clone.offset()));
            drawRarityFish(g2, fishX, toTrackY(ghostPosition), (float) clone.opacity());
        }
        drawRarityFish(g2, fishX, toTrackY(minigame.getFishPosition()),
                (float) minigame.getFishOpacity());

        String shock;
        Color shockColor;
        if (!minigame.canShock()) {
            shock = String.format("Shock %.1fs", minigame.getShockCooldown());
            shockColor = new Color(235, 235, 235);
        } else if (minigame.isFishInBar()) {
            shock = "SPACE: SHOCK!";
            shockColor = new Color(130, 255, 150);
        } else {
            shock = "SPACE: SHOCK (outside zone)";
            shockColor = new Color(255, 205, 90);
        }
        drawOutlinedText(g2, shock, Palette.SMALL_FONT.deriveFont(Font.BOLD, 14f),
                TRACK_X - 190, TRACK_Y + TRACK_HEIGHT / 2, shockColor);

        g2.setColor(Palette.PAPER);
        g2.fillRoundRect(METER_X, TRACK_Y, METER_WIDTH, TRACK_HEIGHT, 10, 10);
        int fill = (int) (minigame.getProgress() * TRACK_HEIGHT);
        g2.setColor(minigame.isFishInBar() ? new Color(90, 210, 110) : new Color(240, 120, 60));
        g2.fillRoundRect(METER_X, TRACK_Y + TRACK_HEIGHT - fill, METER_WIDTH, fill, 10, 10);
        g2.setColor(Palette.INK);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(METER_X, TRACK_Y, METER_WIDTH, TRACK_HEIGHT, 10, 10);
    }

    /**
     * Draws the generic rarity picture with an opacity. The minigame never shows the actual
     * species, so players only learn what they hooked once they land it.
     */
    private void drawRarityFish(Graphics2D g2, int centerX, int centerY, float opacity) {
        Fish fish = session.getMinigame().getFish();
        FishArt.drawRarity(g2, window.getImages(), fish.getRarity(), centerX, centerY,
                RARITY_SPRITE_SIZE, opacity);
    }

    private static int toTrackY(double position) {
        return TRACK_Y + (int) ((1 - position) * TRACK_HEIGHT);
    }

    private void drawCatchCard(Graphics2D g2) {
        CatchReward reward = session.getLastReward();
        if (reward == null) {
            return;
        }
        Rectangle card = catchCardBounds();
        int centerX = card.x + card.width / 2;
        Color rarityColor = Palette.rarityColor(reward.fish().getRarity());

        drawPaperBox(g2, card, 26);
        g2.setColor(rarityColor);
        g2.fillRoundRect(card.x + 12, card.y + 12, card.width - 24, 126, 18, 18);
        g2.setColor(Palette.INK);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(card.x + 12, card.y + 12, card.width - 24, 126, 18, 18);

        FishArt.draw(g2, window.getImages(), reward.fish(), centerX, card.y + 75, 220, 110, false);
        g2.setColor(Palette.INK);
        g2.setFont(Palette.TITLE_FONT.deriveFont(30f));
        drawCentered(g2, reward.fish().getName(), centerX, card.y + 176);
        g2.setFont(Palette.HEADING_FONT);
        g2.setColor(Palette.rarityColor(reward.fish().getRarity()).darker());
        drawCentered(g2, reward.fish().getRarity().getDisplayName(), centerX, card.y + 202);
        g2.setColor(Palette.INK);
        g2.setFont(Palette.BODY_FONT);
        String result = reward.points() > 0 ? "+" + reward.points() + " points" : reward.message();
        if (session.wasLastCatchDoubled() && reward.points() > 0) {
            result += "  (x2 cast bonus)";
        }
        drawCentered(g2, result, centerX, card.y + 228);
        g2.setFont(Palette.SMALL_FONT.deriveFont(Font.ITALIC, 14f));
        drawCenteredWrapped(g2, "\"" + reward.fish().getDescription() + "\"",
                centerX, card.y + 252, card.width - 60);
        drawCatchContinueButton(g2, (getMousePosition() != null && catchContinueButtonBounds().contains(getMousePosition())));

        if (reward.newSpecies()) {
            g2.setColor(new Color(255, 80, 80));
            g2.fillRoundRect(card.x + card.width - 90, card.y - 14, 76, 32, 16, 16);
            g2.setColor(Palette.INK);
            g2.drawRoundRect(card.x + card.width - 90, card.y - 14, 76, 32, 16, 16);
            g2.setColor(Color.WHITE);
            g2.setFont(Palette.HEADING_FONT);
            drawCentered(g2, "NEW!", card.x + card.width - 52, card.y + 9);
        }

        if (session.wasLastCatchDoubled()) {
            String bonusText = "x2 CAST BONUS";
            g2.setFont(Palette.HEADING_FONT);
            FontMetrics bonusMetrics = g2.getFontMetrics();
            int bonusWidth = bonusMetrics.stringWidth(bonusText) + 28;
            int bonusX = card.x + 14;
            int bonusY = card.y - 14;
            g2.setColor(new Color(255, 205, 50));
            g2.fillRoundRect(bonusX, bonusY, bonusWidth, 32, 16, 16);
            g2.setColor(Palette.INK);
            g2.drawRoundRect(bonusX, bonusY, bonusWidth, 32, 16, 16);
            g2.setColor(Palette.INK);
            g2.setFont(Palette.HEADING_FONT);
            drawCentered(g2, bonusText, bonusX + bonusWidth / 2, card.y + 9);
        }
    }

    private void drawCatchContinueButton(Graphics2D g2, boolean hovered) {
        Rectangle button = catchContinueButtonBounds();
        g2.setColor(hovered ? new Color(255, 214, 90) : new Color(255, 236, 170));
        g2.fillRoundRect(button.x, button.y, button.width, button.height, 18, 18);
        g2.setColor(Palette.INK);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(button.x, button.y, button.width, button.height, 18, 18);
        g2.setFont(Palette.HEADING_FONT);
        drawCentered(g2, "Continue", button.x + button.width / 2, button.y + 27);
    }

    private void drawMessage(Graphics2D g2) {
        String text = hint.isEmpty() || !isIdle() ? session.getMessage() : hint;
        if (session.getPhase() == FishingPhase.LOST) {
            text += "  Click to cast again.";
        }
        if (!isIdle()) {
            hint = "";
        }
        Font font = Palette.BODY_FONT.deriveFont(Font.BOLD);
        FontMetrics metrics = g2.getFontMetrics(font);
        int maxWidth = TIMER_AREA.x - BOOK_BUTTON.x - BOOK_BUTTON.width - 40;
        while (metrics.stringWidth(text) + 32 > maxWidth && font.getSize() > 11) {
            font = font.deriveFont(font.getSize2D() - 1);
            metrics = g2.getFontMetrics(font);
        }
        int width = metrics.stringWidth(text) + 32;
        int centerX = (BOOK_BUTTON.x + BOOK_BUTTON.width + TIMER_AREA.x) / 2;
        Rectangle bubble = new Rectangle(centerX - width / 2, getHeight() - 58, width, 38);
        drawPaperBox(g2, bubble, 20);
        g2.setColor(Palette.INK);
        g2.setFont(font);
        g2.drawString(text, bubble.x + 16, bubble.y + 25);
    }

    private static void drawOutlinedText(Graphics2D g2, String text, Font font, int x, int y, Color fill) {
        g2.setFont(font);
        g2.setColor(Palette.INK);
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dy = -2; dy <= 2; dy += 2) {
                g2.drawString(text, x + dx, y + dy);
            }
        }
        g2.setColor(fill);
        g2.drawString(text, x, y);
    }

    private static void drawCentered(Graphics2D g2, String text, int centerX, int baselineY) {
        int width = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, centerX - width / 2, baselineY);
    }

    /** Draws up to two centered lines, wrapping on spaces when the text is too wide. */
    private static void drawCenteredWrapped(Graphics2D g2, String text, int centerX, int baselineY, int maxWidth) {
        FontMetrics metrics = g2.getFontMetrics();
        if (metrics.stringWidth(text) <= maxWidth) {
            drawCentered(g2, text, centerX, baselineY);
            return;
        }
        String[] words = text.split(" ");
        StringBuilder first = new StringBuilder();
        int split = words.length;
        for (int i = 0; i < words.length; i++) {
            String candidate = first.isEmpty() ? words[i] : first + " " + words[i];
            if (metrics.stringWidth(candidate) > maxWidth && !first.isEmpty()) {
                split = i;
                break;
            }
            first.setLength(0);
            first.append(candidate);
        }
        StringBuilder second = new StringBuilder();
        for (int i = split; i < words.length; i++) {
            if (!second.isEmpty()) {
                second.append(' ');
            }
            second.append(words[i]);
        }
        int lineHeight = metrics.getHeight();
        drawCentered(g2, first.toString(), centerX, baselineY - lineHeight / 2);
        drawCentered(g2, second.toString(), centerX, baselineY + lineHeight / 2);
    }

    // ---------------------------------------------------------------- helpers

    /** Handles clicks on the bait slots, the + button, the book and the home button. */
    private final class MouseHandler extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent event) {
            if (!SwingUtilities.isLeftMouseButton(event)) {
                return;
            }
            Point point = event.getPoint();
            if (HOME_BUTTON.contains(point) || (isIdle() && isClickable(point))) {
                onClick(point);
            } else if (session.getPhase() == FishingPhase.CAUGHT) {
                // The catch card is dismissed only by its Continue button.
            } else if (isIdle() || !CURRENT_BAIT_BOX.contains(point)) {
                session.pressMouse();
            }
            requestFocusInWindow();
        }

        @Override
        public void mouseReleased(MouseEvent event) {
            if (SwingUtilities.isLeftMouseButton(event)) {
                session.releaseMouse();
            }
        }

        @Override
        public void mouseMoved(MouseEvent event) {
            setCursor(Cursor.getPredefinedCursor(isClickable(event.getPoint())
                    ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }
    }

    /** Plays a sound for each fishing event. */
    private final class SoundEffects implements FishingEventListener {
        @Override
        public void onCast() {
            window.getSounds().play("cast");
        }

        @Override
        public void onNibble() {
            window.getSounds().play("nibble");
        }

        @Override
        public void onBite(Fish fish) {
            window.getSounds().play("splash");
        }

        @Override
        public void onHooked(Fish fish) {
            window.getSounds().play("reel");
        }

        @Override
        public void onShock(boolean useful) {
            window.getSounds().play(useful ? "shock" : "shock_fail");
        }

        @Override
        public void onCaught(CatchReward reward) {
            window.getSounds().play("catch");
        }

        @Override
        public void onLost(String reason) {
            window.getSounds().play("lost");
        }
    }
}
