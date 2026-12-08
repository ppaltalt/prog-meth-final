package fishing.logic;

import fishing.model.CastZone;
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
 * The screen only has to call {@link #pressSpace()}, {@link #releaseSpace()} and
 * {@link #update(double)} every frame, then draw what the getters report. There is no drawing
 * code here, so the whole flow can be unit tested.
 */
public class FishingSession {

    /** Shortest wait for a real bite, before the cast zone's change. */
    public static final double MIN_WAIT_SECONDS = 3.0;
    /** Longest wait for a real bite, before the cast zone's change. */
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
    private boolean spaceHeld;
    private CastZone castZone = CastZone.OPEN_WATER;
    private double waitElapsed;
    private double lineTime;
    private double biteTime;
    private double nibbleTimeLeft;
    private Fish hookedFish;
    private double hookTimeLeft;
    private LineBalanceMinigame minigame;
    private CatchReward lastReward;
    private String message = "Hold SPACE to cast.";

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

    /** Call when SPACE goes down. Repeated calls while it is held are ignored. */
    public void pressSpace() {
        if (spaceHeld) {
            return;
        }
        spaceHeld = true;
        switch (phase) {
            case READY -> startCharging();
            case WAITING -> reelInEmpty();
            case BITE -> hookFish();
            case CAUGHT, LOST -> reset();
            default -> {
                // CHARGING and FIGHTING read spaceHeld in update()
            }
        }
    }

    /** Call when SPACE goes up. */
    public void releaseSpace() {
        spaceHeld = false;
        if (phase == FishingPhase.CHARGING) {
            cast();
        }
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
            case CHARGING -> castMeter.update(dt);
            case WAITING -> updateWaiting(dt);
            case BITE -> updateBite(dt);
            case FIGHTING -> updateFight(dt);
            default -> {
                // READY, CAUGHT and LOST wait for input
            }
        }
    }

    /** Goes back to READY, for example when leaving the fishing screen. */
    public void reset() {
        phase = FishingPhase.READY;
        hookedFish = null;
        minigame = null;
        nibbleTimeLeft = 0;
        lineTime = 0;
        message = "Hold SPACE to cast.";
    }

    private void startCharging() {
        castMeter.reset();
        phase = FishingPhase.CHARGING;
        message = "Release SPACE to cast!";
    }

    private void cast() {
        Random random = state.getRandom();
        castZone = castMeter.getZone();
        double wait = MIN_WAIT_SECONDS + random.nextDouble() * (MAX_WAIT_SECONDS - MIN_WAIT_SECONDS);
        biteTime = wait * castZone.getWaitMultiplier();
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
        message = castZone.getDisplayName() + " cast. Wait for a bite...";
        for (FishingEventListener listener : listeners) {
            listener.onCast(castZone);
        }
    }

    private void reelInEmpty() {
        reset();
        message = "Too early! Nothing was biting. Hold SPACE to cast again.";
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
        Fish fish = state.getCatchPicker().pickFish(bait, castZone, time);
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
        message = "A bite! Press SPACE!";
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
        message = "Hold SPACE to raise the line bar. Keep the fish inside it!";
        for (FishingEventListener listener : listeners) {
            listener.onHooked(hookedFish);
        }
    }

    private void updateFight(double dt) {
        MinigameResult result = minigame.update(dt, spaceHeld);
        if (result == MinigameResult.CAUGHT) {
            lastReward = hookedFish.onCaught(state.getPlayer(), state.getCollection(), state.getRandom());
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

    /** @return true while SPACE is held */
    public boolean isSpaceHeld() {
        return spaceHeld;
    }

    /** @return the power meter */
    public CastMeter getCastMeter() {
        return castMeter;
    }

    /** @return where the last cast landed */
    public CastZone getCastZone() {
        return castZone;
    }

    /** @return true while a fake nibble is twitching the bobber */
    public boolean isNibbling() {
        return nibbleTimeLeft > 0;
    }

    /** @return the fish on the line, or null before a bite */
    public Fish getHookedFish() {
        return hookedFish;
    }

    /** @return seconds left to press SPACE during a bite */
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
}
