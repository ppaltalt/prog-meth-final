package fishing.logic;

import fishing.model.CatchReward;
import fishing.model.TimeOfDay;
import fishing.model.bait.Bait;
import fishing.model.fish.Fish;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Runs one cast from start to finish: charge, cast, wait, bite, hook, fight, result.
 * <p>
 * The screen only has to call {@link #pressMouse()}, {@link #releaseMouse()},
 * {@link #pressSpace()} and {@link #update(double)} every frame, then draw what the getters
 * report. There is no drawing code here, so the whole flow can be unit tested.
 * <p>
 * The left mouse button is the fishing control: hold it to charge the cast, click during a
 * bite to hook the fish, and hold it during the fight to raise the catch zone. SPACE shocks the
 * fish during the fight.
 * <p>
 * The cast meter has a cast-bonus window. Hitting it doubles the next fish that is caught.
 * The window is used up by one cast attempt and only comes back after a successful catch.
 */
public class FishingSession {

    /** Shortest wait for a real bite. */
    public static final double MIN_WAIT_SECONDS = 3.0;
    /** Longest wait for a real bite. */
    public static final double MAX_WAIT_SECONDS = 10.0;
    /** Most fake nibbles before a real bite. */
    public static final int MAX_FAKE_NIBBLES = 2;
    /** How long the bobber twitches for one fake nibble. */
    public static final double NIBBLE_SECONDS = 0.4;

    private final GameState state;
    private final CastMeter castMeter = new CastMeter();
    private final List<FishingEventListener> listeners = new ArrayList<>();
    private final List<Double> nibbleTimes = new ArrayList<>();

    private FishingPhase phase = FishingPhase.READY;
    private boolean mouseHeld;
    private boolean castBonusWindowOpen = true;
    private boolean castBonusEarned;
    private double waitElapsed;
    private double lineTime;
    private double biteTime;
    private double nibbleTimeLeft;
    private Fish hookedFish;
    private double hookTimeLeft;
    private LineBalanceMinigame minigame;
    private CatchReward lastReward;
    private boolean lastCatchDoubled;
    private String message = "Hold left click to cast.";

    /**
     * @param state the game's state: player, collection, catch picker, clock and randomness
     */
    public FishingSession(GameState state) {
        this.state = Objects.requireNonNull(state);
    }

    /**
     * @param listener gets told about casts, bites, catches and so on
     */
    public void addListener(FishingEventListener listener) {
        listeners.add(listener);
    }

    /**
     * Call when the left mouse button goes down. This starts charging, reels in an empty line,
     * hooks a biting fish, dismisses a lost cast, or raises the catch zone during a fight.
     * Repeated calls while it is held are ignored.
     */
    public void pressMouse() {
        if (mouseHeld) {
            return;
        }
        mouseHeld = true;
        switch (phase) {
            case READY:
                startCharging();
                break;
            case WAITING:
                reelInEmpty();
                break;
            case BITE:
                hookFish();
                break;
            case LOST:
                reset();
                break;
            default:
                // CHARGING and FIGHTING read mouseHeld in update(); CAUGHT is dismissed by the button.
        }
    }

    /** Call when the left mouse button goes up. This releases the cast or lets the zone sink. */
    public void releaseMouse() {
        mouseHeld = false;
        if (phase == FishingPhase.CHARGING) {
            cast();
        }
    }

    /** Call when SPACE goes down. During a fight this shocks the fish. */
    public void pressSpace() {
        if (phase == FishingPhase.FIGHTING) {
            shockFish();
        }
    }

    /** Call when SPACE goes up. Nothing else uses it during fishing. */
    public void releaseSpace() {
        // Only pressSpace does something; kept so the screen can forward both key events.
    }

    /**
     * Moves the session forward. Call once per frame.
     *
     * @param dt seconds since the last frame
     */
    public void update(double dt) {
        if (phase == FishingPhase.WAITING || phase == FishingPhase.BITE || phase == FishingPhase.FIGHTING) {
            lineTime += dt;
        }
        switch (phase) {
            case CHARGING:
                castMeter.update(dt);
                break;
            case WAITING:
                updateWaiting(dt);
                break;
            case BITE:
                updateBite(dt);
                break;
            case FIGHTING:
                updateFight(dt);
                break;
            default:
                // READY, CAUGHT and LOST wait for input
        }
    }

    /** Dismisses the catch card and goes back to READY. */
    public void confirmCatch() {
        if (phase == FishingPhase.CAUGHT) {
            reset();
        }
    }

    /** Goes back to READY, for example when leaving the fishing screen. */
    public void reset() {
        phase = FishingPhase.READY;
        hookedFish = null;
        minigame = null;
        nibbleTimeLeft = 0;
        lineTime = 0;
        lastReward = null;
        lastCatchDoubled = false;
        mouseHeld = false;
        message = "Hold left click to cast.";
    }

    private void startCharging() {
        castMeter.reset();
        phase = FishingPhase.CHARGING;
        message = castBonusWindowOpen
                ? "Release in the gold window for a bonus!"
                : "Release the mouse to cast!";
    }

    private void cast() {
        Random random = state.getRandom();
        boolean bonusHit = castBonusWindowOpen && castMeter.isInBonusWindow();
        if (bonusHit) {
            castBonusEarned = true;
        }
        castBonusWindowOpen = false;

        double wait = MIN_WAIT_SECONDS + random.nextDouble() * (MAX_WAIT_SECONDS - MIN_WAIT_SECONDS);
        biteTime = wait;
        waitElapsed = 0;
        lineTime = 0;
        nibbleTimeLeft = 0;
        nibbleTimes.clear();
        int nibbles = random.nextInt(MAX_FAKE_NIBBLES + 1);
        for (int i = 0; i < nibbles; i++) {
            nibbleTimes.add(0.5 + random.nextDouble() * Math.max(0, biteTime - 1.5));
        }
        Collections.sort(nibbleTimes);
        phase = FishingPhase.WAITING;
        message = bonusHit
                ? "Perfect cast! The next catch is doubled."
                : "Cast! Wait for a bite...";
        for (FishingEventListener listener : listeners) {
            listener.onCast();
        }
    }

    private void reelInEmpty() {
        reset();
        message = "Too early! Nothing was biting. Hold left click to cast again.";
    }

    private void updateWaiting(double dt) {
        waitElapsed += dt;
        if (nibbleTimeLeft > 0) {
            nibbleTimeLeft -= dt;
        }
        while (!nibbleTimes.isEmpty() && waitElapsed >= nibbleTimes.get(0)) {
            nibbleTimes.remove(0);
            nibbleTimeLeft = NIBBLE_SECONDS;
            for (FishingEventListener listener : listeners) {
                listener.onNibble();
            }
        }
        if (waitElapsed >= biteTime) {
            startBite();
        }
    }

    private void startBite() {
        TimeOfDay time = state.getClock().getTimeOfDay();
        Bait bait = state.getPlayer().getEquippedBait();
        Fish fish = state.getCatchPicker().pickFish(bait, time);
        if (fish == null) {
            reset();
            message = "Nothing bites " + bait.getName() + " at this time. Try another bait.";
            return;
        }
        state.getPlayer().consumeEquippedBait();
        hookedFish = fish;
        hookTimeLeft = fish.getRarity().getHookWindowSeconds();
        nibbleTimeLeft = 0;
        phase = FishingPhase.BITE;
        message = "A bite! Click!";
        for (FishingEventListener listener : listeners) {
            listener.onBite(fish);
        }
    }

    private void updateBite(double dt) {
        hookTimeLeft -= dt;
        if (hookTimeLeft <= 0) {
            hookTimeLeft = 0;
            lose("Too slow! The fish stole your bait.");
        }
    }

    private void hookFish() {
        minigame = new LineBalanceMinigame(hookedFish, hookedFish.createBehaviors(state.getRandom()));
        phase = FishingPhase.FIGHTING;
        message = "Hold left click to raise the zone. SPACE shocks the fish!";
        for (FishingEventListener listener : listeners) {
            listener.onHooked(hookedFish);
        }
    }

    private void shockFish() {
        if (minigame == null) {
            return;
        }
        boolean useful = minigame.isFishInBar();
        if (minigame.shock()) {
            message = useful
                    ? "Shock! The catch meter jumps up."
                    : "The shock was wasted: the fish was outside the catch zone.";
            for (FishingEventListener listener : listeners) {
                listener.onShock(useful);
            }
        } else if (minigame.getShockCooldown() > 0) {
            message = "The shock is still recharging.";
        }
    }

    private void updateFight(double dt) {
        MinigameResult result = minigame.update(dt, mouseHeld);
        if (result == MinigameResult.CAUGHT) {
            lastCatchDoubled = castBonusEarned;
            lastReward = hookedFish.onCaught(state.getPlayer(), state.getCollection(),
                    state.getRandom(), castBonusEarned);
            castBonusEarned = false;
            castBonusWindowOpen = true;
            phase = FishingPhase.CAUGHT;
            message = lastReward.message();
            for (FishingEventListener listener : listeners) {
                listener.onCaught(lastReward);
            }
        } else if (result == MinigameResult.ESCAPED) {
            lose("The fish got away!");
        }
    }

    private void lose(String reason) {
        phase = FishingPhase.LOST;
        message = reason;
        for (FishingEventListener listener : listeners) {
            listener.onLost(reason);
        }
    }

    /** @return the current step of the cast */
    public FishingPhase getPhase() {
        return phase;
    }

    /**
     * @return seconds the line has been in the water this cast (waiting, biting and fighting);
     *         it stops when the cast ends and goes back to 0 at the next cast
     */
    public double getLineTime() {
        return lineTime;
    }

    /** @return the line to show the player */
    public String getMessage() {
        return message;
    }

    /** @return true while the left mouse button is held */
    public boolean isMouseHeld() {
        return mouseHeld;
    }

    /** @return true if the cast-bonus window is still available this round */
    public boolean isCastBonusWindowOpen() {
        return castBonusWindowOpen;
    }

    /** @return true if the next catch will be doubled */
    public boolean hasCastBonus() {
        return castBonusEarned;
    }

    /** @return the power meter */
    public CastMeter getCastMeter() {
        return castMeter;
    }

    /** @return true while a fake nibble is twitching the bobber */
    public boolean isNibbling() {
        return nibbleTimeLeft > 0;
    }

    /** @return the fish on the line, or null before a bite */
    public Fish getHookedFish() {
        return hookedFish;
    }

    /** @return seconds left to click during a bite */
    public double getHookTimeLeft() {
        return hookTimeLeft;
    }

    /** @return the current fight, or null when not fighting */
    public LineBalanceMinigame getMinigame() {
        return minigame;
    }

    /** @return what the last landed fish gave, or null if none yet */
    public CatchReward getLastReward() {
        return lastReward;
    }

    /** @return true if the last landed fish had the cast bonus applied to it */
    public boolean wasLastCatchDoubled() {
        return lastCatchDoubled;
    }
}
