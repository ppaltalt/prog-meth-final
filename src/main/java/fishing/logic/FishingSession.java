package fishing.logic;

import fishing.model.TimeOfDay;
import fishing.model.bait.Bait;
import fishing.model.fish.Fish;

import java.util.Random;

/**
 * Handles one cast from start to end: charge the cast, wait, bite, minigame, result.
 * The fishing screen calls pressMouse(), releaseMouse(), pressSpace() and update() and then
 * draws whatever the getters say. There's no drawing code here so it can be tested with JUnit.
 * <p>
 * The cast bonus window shows on the power meter until it is used by one cast. Hitting it
 * doubles the next fish that is caught. The window only comes back after a fish is caught.
 */
public class FishingSession {
    /** Shortest wait before a fish takes the bait, in seconds. */
    public static final double MIN_WAIT = 3.0;
    /** Longest wait before a fish takes the bait, in seconds. */
    public static final double MAX_WAIT = 10.0;

    private GameState game;
    private CastMeter castMeter = new CastMeter();

    private FishingPhase phase = FishingPhase.READY;
    private boolean mouseHeld = false;
    private String message = "Hold left click to cast.";

    private boolean bonusWindowOpen = true;
    private boolean castBonus = false;
    private boolean lastCatchDoubled = false;

    private double waitTime;
    private double biteTime;
    private double hookTimeLeft;

    private Fish hookedFish;
    private LineBalanceMinigame minigame;
    private int lastPoints;
    private boolean lastWasNew;

    /**
     * Creates a fishing session for a game.
     *
     * @param game the game state (player, fish, clock and so on)
     */
    public FishingSession(GameState game) {
        this.game = game;
    }

    /**
     * Call this when the left mouse button is pressed. What it does depends on the phase:
     * start charging, reel in an empty line, hook a biting fish, or close the result.
     * During the minigame holding the button moves the Catch Zone up.
     */
    public void pressMouse() {
        if (mouseHeld) {
            return;
        }
        mouseHeld = true;

        if (phase == FishingPhase.READY) {
            castMeter.reset();
            phase = FishingPhase.CHARGING;
            if (bonusWindowOpen) {
                message = "Let go in the gold window for a cast bonus!";
            } else {
                message = "Let go to cast!";
            }
        } else if (phase == FishingPhase.WAITING) {
            reset();
            message = "You reeled in before anything bit. Hold left click to cast again.";
        } else if (phase == FishingPhase.BITE) {
            startFight();
        } else if (phase == FishingPhase.CAUGHT || phase == FishingPhase.LOST) {
            reset();
        }
    }

    /**
     * Call this when the left mouse button is let go. Casts the line if the meter was charging.
     */
    public void releaseMouse() {
        mouseHeld = false;
        if (phase == FishingPhase.CHARGING) {
            cast();
        }
    }

    /**
     * Call this when SPACE is pressed. During the minigame it shocks the fish.
     *
     * @return true if a shock was used
     */
    public boolean pressSpace() {
        if (phase != FishingPhase.FIGHTING) {
            return false;
        }
        boolean inZone = minigame.isFishInBar();
        boolean used = minigame.shock();
        if (used && inZone) {
            message = "Shock! The progress bar jumps up.";
        } else if (used) {
            message = "The shock missed: the fish was outside the Catch Zone.";
        }
        if (minigame.isCaught()) {
            landFish();
        }
        return used;
    }

    /**
     * Updates the session. Call this every frame.
     *
     * @param dt time since the last frame in seconds
     */
    public void update(double dt) {
        if (phase == FishingPhase.CHARGING) {
            castMeter.update(dt);
        } else if (phase == FishingPhase.WAITING) {
            waitTime += dt;
            if (waitTime >= biteTime) {
                startBite();
            }
        } else if (phase == FishingPhase.BITE) {
            hookTimeLeft -= dt;
            if (hookTimeLeft <= 0) {
                hookTimeLeft = 0;
                phase = FishingPhase.LOST;
                message = "Too slow! The fish swam away.";
            }
        } else if (phase == FishingPhase.FIGHTING) {
            minigame.update(dt, mouseHeld);
            if (minigame.isCaught()) {
                landFish();
            } else if (minigame.isEscaped()) {
                phase = FishingPhase.LOST;
                message = "Time's up! The fish swam away.";
            }
        }
    }

    /**
     * Goes back to the READY phase, for example when leaving the screen.
     */
    public void reset() {
        phase = FishingPhase.READY;
        hookedFish = null;
        minigame = null;
        hookTimeLeft = 0;
        message = "Hold left click to cast.";
    }

    /**
     * Forgets that the mouse button is held, for example when leaving the screen.
     */
    public void forgetMouse() {
        mouseHeld = false;
    }

    private void cast() {
        Random random = game.getRandom();
        boolean bonusHit = bonusWindowOpen && castMeter.isInBonusWindow();
        if (bonusHit) {
            castBonus = true;
        }
        bonusWindowOpen = false;

        biteTime = MIN_WAIT + random.nextDouble() * (MAX_WAIT - MIN_WAIT);
        waitTime = 0;
        phase = FishingPhase.WAITING;
        if (bonusHit) {
            message = "Cast bonus! The next fish counts twice. Wait for a bite...";
        } else {
            message = "Wait for a bite... (click to reel in)";
        }
    }

    private void startBite() {
        Bait bait = game.getPlayer().getEquippedBait();
        TimeOfDay time = game.getClock().getTimeOfDay();
        Fish fish = game.getCatchPicker().pickFish(bait, time);
        if (fish == null) {
            reset();
            message = "Nothing bites " + bait.getName() + " right now. Try another bait.";
            return;
        }
        game.getPlayer().useEquippedBait();
        hookedFish = fish;
        hookTimeLeft = fish.getRarity().getHookWindow();
        phase = FishingPhase.BITE;
        message = "A fish took the bait! Click!";
    }

    private void startFight() {
        minigame = new LineBalanceMinigame(hookedFish, hookedFish.createBehaviors(game.getRandom()));
        phase = FishingPhase.FIGHTING;
        message = "Hold left click to raise the Catch Zone. SPACE shocks the fish!";
    }

    private void landFish() {
        int discovered = game.getCollection().getSpeciesCaught();
        lastCatchDoubled = castBonus;
        lastPoints = hookedFish.onCaught(game.getPlayer(), discovered, castBonus);
        lastWasNew = game.getCollection().addCatch(hookedFish);
        message = hookedFish.getCatchMessage(lastPoints, castBonus);
        castBonus = false;
        bonusWindowOpen = true;
        phase = FishingPhase.CAUGHT;
    }

    /**
     * Gets the current phase.
     *
     * @return the phase
     */
    public FishingPhase getPhase() {
        return phase;
    }

    /**
     * Checks if nothing is happening, so the player can change bait or open other screens.
     *
     * @return true in READY, CAUGHT or LOST
     */
    public boolean isIdle() {
        return phase == FishingPhase.READY || phase == FishingPhase.CAUGHT || phase == FishingPhase.LOST;
    }

    /**
     * Gets the text to show at the bottom of the screen.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Checks if the left mouse button is held.
     *
     * @return true while it is held
     */
    public boolean isMouseHeld() {
        return mouseHeld;
    }

    /**
     * Gets the power meter.
     *
     * @return the cast meter
     */
    public CastMeter getCastMeter() {
        return castMeter;
    }

    /**
     * Checks if the cast bonus window is shown on the power meter.
     *
     * @return true until a cast uses it, and again after the next catch
     */
    public boolean isBonusWindowOpen() {
        return bonusWindowOpen;
    }

    /**
     * Checks if the next fish caught will be doubled.
     *
     * @return true if the cast bonus was hit and no fish has been caught since
     */
    public boolean hasCastBonus() {
        return castBonus;
    }

    /**
     * Checks if the last fish caught was doubled by the cast bonus.
     *
     * @return true if it was doubled
     */
    public boolean wasLastCatchDoubled() {
        return lastCatchDoubled;
    }

    /**
     * Gets how many seconds are left to click after a bite.
     *
     * @return the time left in the hook window
     */
    public double getHookTimeLeft() {
        return hookTimeLeft;
    }

    /**
     * Gets the fish that took the bait, or the last one caught or lost.
     *
     * @return the fish, or null if there isn't one
     */
    public Fish getHookedFish() {
        return hookedFish;
    }

    /**
     * Gets the current minigame.
     *
     * @return the minigame, or null before the player hooks a fish
     */
    public LineBalanceMinigame getMinigame() {
        return minigame;
    }

    /**
     * Gets the points from the last fish caught.
     *
     * @return the points
     */
    public int getLastPoints() {
        return lastPoints;
    }

    /**
     * Checks if the last fish caught was a new species.
     *
     * @return true if it was new
     */
    public boolean isLastCatchNew() {
        return lastWasNew;
    }
}
