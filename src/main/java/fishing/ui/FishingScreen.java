package fishing.ui;

import fishing.logic.FishingEventListener;
import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;
import fishing.logic.GameState;
import fishing.logic.LineBalanceMinigame;
import fishing.model.CastZone;
import fishing.model.CatchReward;
import fishing.model.Player;
import fishing.model.TimeOfDay;
import fishing.model.bait.Bait;
import fishing.model.bait.NormalBait;
import fishing.model.fish.Fish;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.DefaultListCellRenderer;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;

/**
 * The lake. Draws the cast, the bobber, the line-balance fight and the catch card, and passes
 * SPACE presses to the {@link FishingSession}, which holds all the rules.
 */
public class FishingScreen extends GameScreen {

    private static final int FRAME_MILLIS = 16;
    private static final double MAX_FRAME_SECONDS = 0.05;
    private static final double JOLT_SHAKE_THRESHOLD = 0.08;
    private static final double SHAKE_SECONDS = 0.25;
    private static final int TOP_BAR_HEIGHT = 46;
    private static final int WATER_TOP = 330;
    private static final Point ROD_HAND = new Point(182, 248);
    private static final Point ROD_TIP = new Point(270, 150);
    private static final Point ROD_TIP_BENT = new Point(262, 190);
    private static final int TRACK_X = 822;
    private static final int TRACK_Y = 110;
    private static final int TRACK_WIDTH = 48;
    private static final int TRACK_HEIGHT = 400;
    private static final int METER_X = 884;
    private static final int METER_WIDTH = 18;
    private static final Font EXCLAIM_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 40);

    private final FishingSession session;
    private final Timer timer;
    private final JComboBox<Bait> baitBox = new JComboBox<>();
    private final JLabel infoLabel;
    private boolean updatingBaitBox;
    private long lastFrameNanos;
    private double animationTime;
    private double shakeTimeLeft;

    /**
     * @param window the game window
     */
    public FishingScreen(GameWindow window) {
        super(window);
        session = new FishingSession(window.getGameState());
        session.addListener(new SoundEffects());
        infoLabel = createLabel("", Palette.BODY_FONT);
        setLayout(new BorderLayout());
        setFocusable(true);
        add(buildTopBar(), BorderLayout.NORTH);
        bindSpaceKey();
        timer = new Timer(FRAME_MILLIS, event -> tick());
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        bar.setOpaque(false);
        baitBox.setFocusable(false);
        baitBox.setRenderer(new BaitRenderer());
        baitBox.addActionListener(event -> onBaitChosen());
        bar.add(createButton("Menu", () -> window.showScreen(GameWindow.MENU)));
        bar.add(createLabel("Bait:", Palette.BODY_FONT));
        bar.add(baitBox);
        bar.add(infoLabel);
        return bar;
    }

    private void bindSpaceKey() {
        InputMap inputs = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = getActionMap();
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), "spaceDown");
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), "spaceUp");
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
    }

    @Override
    protected void refresh() {
        refreshBaitBox();
        updateInfo();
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
        FishingPhase phase = session.getPhase();
        baitBox.setEnabled(phase == FishingPhase.READY || phase == FishingPhase.CAUGHT
                || phase == FishingPhase.LOST);
        updateInfo();
        repaint();
    }

    private void refreshBaitBox() {
        updatingBaitBox = true;
        Player player = window.getGameState().getPlayer();
        baitBox.removeAllItems();
        baitBox.addItem(new NormalBait());
        for (Bait bait : player.getInventory().getAllBait().keySet()) {
            baitBox.addItem(bait);
        }
        baitBox.setSelectedItem(player.getEquippedBait());
        updatingBaitBox = false;
    }

    private void onBaitChosen() {
        if (updatingBaitBox || !(baitBox.getSelectedItem() instanceof Bait bait)) {
            return;
        }
        try {
            window.getGameState().getPlayer().equipBait(bait);
        } catch (IllegalStateException e) {
            refreshBaitBox();
        }
    }

    private void updateInfo() {
        GameState state = window.getGameState();
        String text = "Points: " + state.getPlayer().getPoints()
                + "    Time: " + state.getClock().getTimeOfDay().getDisplayName()
                + "    Collection: " + state.getCollection().getSpeciesCaught()
                + " / " + state.getCatalog().getCollectibleCount();
        if (!text.equals(infoLabel.getText())) {
            infoLabel.setText(text);
        }
    }

    private String describeBait(Bait bait) {
        if (bait.isUnlimited()) {
            return bait.getName() + " (unlimited)";
        }
        int count = window.getGameState().getPlayer().getInventory().getCount(bait);
        return bait.getName() + " (" + count + " left)";
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (shakeTimeLeft > 0) {
            g2.translate(Math.sin(animationTime * 90) * 4, Math.cos(animationTime * 70) * 3);
        }
        drawBackground(g2, window.getGameState().getClock().getTimeOfDay());
        drawFisher(g2);
        switch (session.getPhase()) {
            case CHARGING -> drawCastMeter(g2);
            case WAITING, BITE -> drawLineAndBobber(g2);
            case FIGHTING -> {
                drawLineAndBobber(g2);
                drawMinigame(g2);
            }
            case CAUGHT -> drawCatchCard(g2);
            default -> {
                // READY and LOST: just the lake
            }
        }
        drawMessage(g2);
        g2.dispose();

        g.setColor(new Color(0, 0, 0, 110));
        g.fillRect(0, 0, getWidth(), TOP_BAR_HEIGHT);
    }

    private void drawBackground(Graphics2D g2, TimeOfDay time) {
        int width = getWidth();
        int height = getHeight();
        Color sky = Palette.skyColor(time);
        g2.setPaint(new GradientPaint(0, 0, sky, 0, WATER_TOP, sky.brighter()));
        g2.fillRect(-10, -10, width + 20, WATER_TOP + 10);
        drawSunOrMoon(g2, time);

        Color water = Palette.waterColor(time);
        g2.setPaint(new GradientPaint(0, WATER_TOP, water, 0, height, water.darker()));
        g2.fillRect(-10, WATER_TOP, width + 20, height - WATER_TOP + 10);

        g2.setColor(new Color(255, 255, 255, 40));
        g2.setStroke(new BasicStroke(2));
        for (int row = 0; row < 8; row++) {
            int y = WATER_TOP + 30 + row * 36;
            int offset = (int) ((animationTime * 20 + row * 57) % 120);
            for (int x = -120 + offset; x < width; x += 120) {
                g2.drawLine(x, y, x + 40, y);
            }
        }

        g2.setColor(new Color(110, 75, 45));
        g2.fillRect(-10, WATER_TOP - 20, 240, 22);
        g2.setColor(new Color(85, 55, 30));
        for (int x = 20; x < 230; x += 70) {
            g2.fillRect(x, WATER_TOP, 12, 60);
        }
    }

    private void drawSunOrMoon(Graphics2D g2, TimeOfDay time) {
        switch (time) {
            case DAY -> {
                g2.setColor(new Color(255, 230, 90));
                g2.fillOval(640, 60, 70, 70);
            }
            case DAWN, DUSK -> {
                g2.setColor(new Color(255, 150, 70));
                g2.fillOval(600, WATER_TOP - 45, 90, 90);
            }
            case NIGHT -> {
                g2.setColor(new Color(255, 255, 255, 180));
                for (int i = 0; i < 40; i++) {
                    g2.fillOval((i * 137) % getWidth(), (i * 71) % (WATER_TOP - 70) + TOP_BAR_HEIGHT, 2, 2);
                }
                g2.setColor(new Color(240, 240, 220));
                g2.fillOval(640, 60, 60, 60);
                g2.setColor(Palette.skyColor(time));
                g2.fillOval(658, 52, 56, 56);
            }
        }
    }

    private void drawFisher(Graphics2D g2) {
        int feetY = WATER_TOP - 20;
        BufferedImage image = window.getImages().get("player.png");
        if (image != null) {
            g2.drawImage(image, 110, feetY - 130, 90, 130, null);
        } else {
            int x = 150;
            boolean night = window.getGameState().getClock().getTimeOfDay() == TimeOfDay.NIGHT;
            g2.setColor(night ? new Color(215, 215, 225) : new Color(35, 35, 45));
            g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x, feetY, x + 10, feetY - 40);
            g2.drawLine(x + 20, feetY, x + 10, feetY - 40);
            g2.drawLine(x + 10, feetY - 40, x + 10, feetY - 85);
            g2.drawLine(x + 10, feetY - 72, ROD_HAND.x, ROD_HAND.y);
            g2.fillOval(x - 2, feetY - 112, 24, 24);
        }
        Point tip = rodTip();
        g2.setColor(new Color(95, 60, 30));
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (session.getPhase() == FishingPhase.FIGHTING) {
            g2.draw(new QuadCurve2D.Double(ROD_HAND.x, ROD_HAND.y, ROD_HAND.x + 60, ROD_HAND.y - 80, tip.x, tip.y));
        } else {
            g2.drawLine(ROD_HAND.x, ROD_HAND.y, tip.x, tip.y);
        }
    }

    private Point rodTip() {
        return session.getPhase() == FishingPhase.FIGHTING ? ROD_TIP_BENT : ROD_TIP;
    }

    private static int bobberX(CastZone zone) {
        return switch (zone) {
            case SHALLOW -> 380;
            case OPEN_WATER -> 560;
            case DEEP -> 720;
        };
    }

    private void drawCastMeter(Graphics2D g2) {
        int x = 60;
        int y = 90;
        int width = 26;
        int height = 200;
        int deepTop = y;
        int openTop = y + (int) ((1 - CastZone.DEEP_MIN_POWER) * height);
        int shallowTop = y + (int) ((1 - CastZone.OPEN_WATER_MIN_POWER) * height);
        g2.setColor(new Color(255, 205, 60));
        g2.fillRect(x, deepTop, width, openTop - deepTop);
        g2.setColor(new Color(70, 150, 230));
        g2.fillRect(x, openTop, width, shallowTop - openTop);
        g2.setColor(new Color(150, 150, 150));
        g2.fillRect(x, shallowTop, width, y + height - shallowTop);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(x, y, width, height);

        int markerY = y + height - (int) (session.getCastMeter().getPower() * height);
        g2.setStroke(new BasicStroke(4));
        g2.drawLine(x - 6, markerY, x + width + 6, markerY);
        g2.setFont(Palette.HEADING_FONT);
        g2.drawString(session.getCastMeter().getZone().getDisplayName(), x + width + 14, markerY + 7);
    }

    private void drawLineAndBobber(Graphics2D g2) {
        FishingPhase phase = session.getPhase();
        boolean taut = phase == FishingPhase.FIGHTING;
        int bobberX = bobberX(session.getCastZone());
        int bobberY = WATER_TOP + 14 + (int) (Math.sin(animationTime * 3) * 3);
        if (session.isNibbling()) {
            bobberY += (int) (Math.sin(animationTime * 60) * 4);
        }
        if (phase == FishingPhase.BITE || taut) {
            bobberY += 10;
        }

        Point tip = rodTip();
        g2.setColor(new Color(240, 240, 240, 210));
        g2.setStroke(new BasicStroke(1.5f));
        if (taut) {
            g2.drawLine(tip.x, tip.y, bobberX, bobberY);
        } else {
            g2.draw(new QuadCurve2D.Double(tip.x, tip.y, (tip.x + bobberX) / 2.0, bobberY + 30, bobberX, bobberY));
        }
        g2.setColor(Color.WHITE);
        g2.fillOval(bobberX - 8, bobberY - 8, 16, 16);
        g2.setColor(new Color(220, 40, 40));
        g2.fillArc(bobberX - 8, bobberY - 8, 16, 16, 0, 180);

        if (phase == FishingPhase.BITE) {
            drawBiteAlert(g2, bobberX, bobberY);
        }
    }

    private void drawBiteAlert(Graphics2D g2, int bobberX, int bobberY) {
        Fish fish = session.getHookedFish();
        int splash = 24 + fish.getRarity().ordinal() * 14;
        g2.setColor(new Color(255, 255, 255, 150));
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(bobberX - splash, bobberY - splash / 3, splash * 2, splash * 2 / 3);

        g2.setColor(new Color(255, 230, 60));
        g2.setFont(EXCLAIM_FONT);
        g2.drawString("!", bobberX - 6, bobberY - 26);

        double share = session.getHookTimeLeft() / fish.getRarity().getHookWindowSeconds();
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(bobberX - 30, bobberY - 82, 60, 8, 8, 8);
        g2.setColor(new Color(255, 220, 60));
        g2.fillRoundRect(bobberX - 30, bobberY - 82, (int) (60 * share), 8, 8, 8);
    }

    private void drawMinigame(Graphics2D g2) {
        LineBalanceMinigame minigame = session.getMinigame();
        g2.setColor(Palette.PANEL);
        g2.fillRoundRect(TRACK_X - 22, TRACK_Y - 44, 124, TRACK_HEIGHT + 64, 20, 20);
        g2.setColor(Palette.TEXT);
        g2.setFont(Palette.HEADING_FONT);
        g2.drawString("Reel!", TRACK_X - 2, TRACK_Y - 16);

        g2.setColor(new Color(25, 55, 95));
        g2.fillRoundRect(TRACK_X, TRACK_Y, TRACK_WIDTH, TRACK_HEIGHT, 12, 12);

        int barTop = toTrackY(minigame.getBarPosition() + minigame.getBarSize() / 2);
        int barHeight = (int) (minigame.getBarSize() * TRACK_HEIGHT);
        g2.setColor(minigame.isFishInBar() ? Palette.BAR_ON_FISH : Palette.BAR_OFF_FISH);
        g2.fillRoundRect(TRACK_X + 3, barTop, TRACK_WIDTH - 6, barHeight, 10, 10);

        FishArt.draw(g2, window.getImages(), minigame.getFish(), TRACK_X + TRACK_WIDTH / 2,
                toTrackY(minigame.getFishPosition()), 40, 22, false);

        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(METER_X, TRACK_Y, METER_WIDTH, TRACK_HEIGHT, 8, 8);
        int fill = (int) (minigame.getProgress() * TRACK_HEIGHT);
        g2.setColor(minigame.isFishInBar() ? new Color(90, 220, 120) : new Color(240, 120, 60));
        g2.fillRoundRect(METER_X, TRACK_Y + TRACK_HEIGHT - fill, METER_WIDTH, fill, 8, 8);
    }

    private static int toTrackY(double position) {
        return TRACK_Y + (int) ((1 - position) * TRACK_HEIGHT);
    }

    private void drawCatchCard(Graphics2D g2) {
        CatchReward reward = session.getLastReward();
        if (reward == null) {
            return;
        }
        int width = 440;
        int height = 260;
        int x = (getWidth() - width) / 2;
        int y = 140;
        int centerX = x + width / 2;
        Color rarityColor = Palette.rarityColor(reward.fish().getRarity());

        g2.setColor(Palette.PANEL);
        g2.fillRoundRect(x, y, width, height, 24, 24);
        g2.setColor(rarityColor);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(x, y, width, height, 24, 24);

        FishArt.draw(g2, window.getImages(), reward.fish(), centerX, y + 75, 130, 70, false);
        g2.setColor(Palette.TEXT);
        g2.setFont(Palette.TITLE_FONT.deriveFont(30f));
        drawCentered(g2, reward.fish().getName(), centerX, y + 160);
        g2.setColor(rarityColor);
        g2.setFont(Palette.HEADING_FONT);
        drawCentered(g2, reward.fish().getRarity().getDisplayName(), centerX, y + 188);
        g2.setColor(Palette.TEXT);
        g2.setFont(Palette.BODY_FONT);
        String result = reward.points() > 0 ? "+" + reward.points() + " points" : reward.message();
        drawCentered(g2, result, centerX, y + 216);
        g2.setFont(Palette.SMALL_FONT);
        drawCentered(g2, "Press SPACE to continue", centerX, y + 244);

        if (reward.newSpecies()) {
            g2.setColor(new Color(255, 80, 80));
            g2.fillRoundRect(x + width - 84, y + 14, 70, 28, 14, 14);
            g2.setColor(Color.WHITE);
            g2.setFont(Palette.HEADING_FONT);
            drawCentered(g2, "NEW!", x + width - 49, y + 35);
        }
    }

    private void drawMessage(Graphics2D g2) {
        String text = session.getMessage();
        if (session.getPhase() == FishingPhase.LOST) {
            text += "  Press SPACE to cast again.";
        }
        g2.setFont(Palette.BODY_FONT);
        FontMetrics metrics = g2.getFontMetrics();
        int width = metrics.stringWidth(text) + 40;
        int x = (getWidth() - width) / 2;
        int y = getHeight() - 60;
        g2.setColor(Palette.PANEL);
        g2.fillRoundRect(x, y, width, 36, 18, 18);
        g2.setColor(Palette.TEXT);
        g2.drawString(text, x + 20, y + 24);
    }

    private static void drawCentered(Graphics2D g2, String text, int centerX, int baselineY) {
        int width = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, centerX - width / 2, baselineY);
    }

    // ---------------------------------------------------------------- helpers

    /** Shows each bait in the drop-down with how many are left. */
    private final class BaitRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Bait bait) {
                setText(describeBait(bait));
            }
            return this;
        }
    }

    /** Plays a sound for each fishing event, and updates the bait list when bait is used or found. */
    private final class SoundEffects implements FishingEventListener {
        @Override
        public void onCast(CastZone zone) {
            window.getSounds().play("cast");
        }

        @Override
        public void onNibble() {
            window.getSounds().play("nibble");
        }

        @Override
        public void onBite(Fish fish) {
            window.getSounds().play("splash");
            refreshBaitBox();
        }

        @Override
        public void onHooked(Fish fish) {
            window.getSounds().play("reel");
        }

        @Override
        public void onCaught(CatchReward reward) {
            window.getSounds().play("catch");
            refreshBaitBox();
        }

        @Override
        public void onLost(String reason) {
            window.getSounds().play("lost");
        }
    }
}
