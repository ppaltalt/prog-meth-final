package fishing.ui;

import fishing.logic.FishingPhase;
import fishing.logic.FishingSession;
import fishing.logic.LineBalanceMinigame;
import fishing.model.bait.Bait;

import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;

/**
 * The lake screen where the fishing happens. It sends mouse clicks and SPACE to the
 * FishingSession (which has all the rules), plays the sounds, and asks each
 * ScreenPart to draw itself on a Canvas. An AnimationTimer runs the game loop once every frame.
 */
public class FishingScreen extends GameScreen {
    private FishingSession session;
    private Canvas canvas;
    private GameLoop loop;
    private double animTime;

    private BaitPanel baitPanel;
    private Hud hud;
    private ArrayList<ScreenPart> parts = new ArrayList<>();

    private FishingPhase lastPhase = FishingPhase.READY;

    /**
     * Creates the fishing screen.
     *
     * @param window the game window
     */
    public FishingScreen(GameWindow window) {
        super(window);
        session = new FishingSession(window.getGame());
        baitPanel = new BaitPanel(window, session);
        hud = new Hud(window, session);

        parts.add(new LakeScene(window, session));
        parts.add(new CastPowerBar(window, session));
        parts.add(baitPanel);
        parts.add(hud);
        parts.add(new FishingBar(window, session));
        parts.add(new CatchCard(window, session));

        canvas = new Canvas(GameWindow.SCREEN_WIDTH, GameWindow.SCREEN_HEIGHT);
        canvas.setOnMousePressed(new MousePressHandler());
        canvas.setOnMouseReleased(new MouseReleaseHandler());
        getChildren().add(canvas);
        loop = new GameLoop();
    }

    @Override
    public void onEnter() {
        session.forgetMouse();
        session.reset();
        lastPhase = FishingPhase.READY;
        loop.restart();
        loop.start();
    }

    @Override
    public void onExit() {
        loop.stop();
        session.forgetMouse();
        session.reset();
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.SPACE) {
            shock();
        } else if (key == KeyCode.ESCAPE) {
            window.showScreen(GameWindow.MENU);
        }
    }

    private void shock() {
        LineBalanceMinigame minigame = session.getMinigame();
        if (session.getPhase() != FishingPhase.FIGHTING || !minigame.canShock()) {
            return;
        }
        boolean inZone = minigame.isFishInBar();
        session.pressSpace();
        if (inZone) {
            window.getSounds().play("shock");
        } else {
            window.getSounds().play("shock_fail");
        }
    }

    private void update(double dt) {
        animTime += dt;
        session.update(dt);
        playSounds();
        draw();
    }

    private void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        for (ScreenPart part : parts) {
            part.draw(gc, animTime);
        }
    }

    /** Plays a sound whenever the phase changes. */
    private void playSounds() {
        FishingPhase phase = session.getPhase();
        if (phase != lastPhase) {
            if (phase == FishingPhase.WAITING) {
                window.getSounds().play("cast");
            } else if (phase == FishingPhase.BITE) {
                window.getSounds().play("splash");
            } else if (phase == FishingPhase.FIGHTING) {
                window.getSounds().play("reel");
            } else if (phase == FishingPhase.CAUGHT) {
                window.getSounds().play("catch");
            } else if (phase == FishingPhase.LOST) {
                window.getSounds().play("lost");
            }
            lastPhase = phase;
        }
    }

    private void handlePress(double x, double y) {
        if (hud.isHomeButton(x, y)) {
            window.showScreen(GameWindow.MENU);
            return;
        }
        if (session.isIdle() && handleButtons(x, y)) {
            return;
        }
        session.pressMouse();
    }

    /**
     * Handles a click on the book, the + button or a bait slot.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return true if one of them was clicked
     */
    private boolean handleButtons(double x, double y) {
        if (session.getPhase() == FishingPhase.CAUGHT) {
            return false;
        }
        Bait bait = baitPanel.getBaitAt(x, y);
        if (hud.isBookButton(x, y)) {
            window.showScreen(GameWindow.COLLECTION);
        } else if (baitPanel.isPlusButton(x, y)) {
            window.showScreen(GameWindow.SHOP);
        } else if (bait != null) {
            session.reset();
            equipBait(bait);
        } else {
            return false;
        }
        return true;
    }

    private void equipBait(Bait bait) {
        try {
            window.getGame().getPlayer().equipBait(bait);
            hud.setHint(bait.getName() + " is on the hook.");
        } catch (IllegalStateException e) {
            hud.setHint(e.getMessage() + ". Press + to buy some.");
        }
    }

    /** Handles the left mouse button going down. */
    private class MousePressHandler implements EventHandler<MouseEvent> {
        @Override
        public void handle(MouseEvent e) {
            if (e.getButton() == MouseButton.PRIMARY) {
                handlePress(e.getX(), e.getY());
            }
        }
    }

    /** Handles the left mouse button going up. */
    private class MouseReleaseHandler implements EventHandler<MouseEvent> {
        @Override
        public void handle(MouseEvent e) {
            if (e.getButton() == MouseButton.PRIMARY) {
                session.releaseMouse();
            }
        }
    }

    /**
     * The game loop. JavaFX calls handle() once every frame (about 60 times a second)
     * with the current time in nanoseconds.
     */
    private class GameLoop extends AnimationTimer {
        private long lastTime = 0;

        /**
         * Forgets the last frame time, so the first frame after the screen opens doesn't jump.
         */
        public void restart() {
            lastTime = 0;
        }

        @Override
        public void handle(long now) {
            if (lastTime == 0) {
                lastTime = now;
            }
            double dt = (now - lastTime) / 1000000000.0;
            lastTime = now;
            if (dt > 0.05) {
                dt = 0.05;
            }
            update(dt);
        }
    }
}
