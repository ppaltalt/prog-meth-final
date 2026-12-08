package fishing.logic;

import fishing.model.fish.Fish;
import fishing.model.behavior.FishBehavior;

import java.util.List;

/**
 * The line-balance fight. The fish moves along a vertical track using its behaviours. The player
 * holds SPACE to push the line bar up and lets go to let it sink. While the fish is inside the bar
 * the catch meter fills; while it is outside, the meter drains.
 * <p>
 * Positions run from 0.0 (bottom of the track) to 1.0 (top). This class has no drawing code,
 * so it can be tested on its own.
 */
public class LineBalanceMinigame {

    /** Catch meter at the start of a fight. */
    public static final double START_PROGRESS = 0.30;
    /** Share of the meter lost per second while the fish is outside the bar. */
    public static final double DRAIN_PER_SECOND = 0.10;
    /** How fast the bar speeds up while SPACE is held, in track units per second squared. */
    public static final double LIFT_ACCELERATION = 3.0;
    /** How fast the bar speeds up downward when SPACE is released. */
    public static final double GRAVITY = 2.5;
    /** The bar's top speed, in track units per second. */
    public static final double MAX_BAR_SPEED = 1.2;
    /** Share of its speed the bar keeps when it bounces off the bottom. */
    public static final double BOUNCE = 0.3;

    private final Fish fish;
    private final List<FishBehavior> behaviors;
    private final double barSize;

    private double fishPosition = 0.5;
    private double barPosition = 0.5;
    private double barVelocity;
    private double progress = START_PROGRESS;
    private double lastFishMove;
    private MinigameResult result = MinigameResult.IN_PROGRESS;

    /**
     * @param fish the hooked fish; its rarity sets the bar size, speed and fill rate
     * @param behaviors how the fish moves, usually {@code fish.createBehaviors(random)}
     */
    public LineBalanceMinigame(Fish fish, List<FishBehavior> behaviors) {
        this.fish = fish;
        this.behaviors = List.copyOf(behaviors);
        this.barSize = fish.getRarity().getBarSize();
    }

    /**
     * Runs one frame of the fight.
     *
     * @param dt seconds since the last frame
     * @param reeling true while SPACE is held
     * @return how the fight stands after this frame
     */
    public MinigameResult update(double dt, boolean reeling) {
        if (result != MinigameResult.IN_PROGRESS) {
            return result;
        }
        moveBar(dt, reeling);
        moveFish(dt);
        updateProgress(dt);
        return result;
    }

    private void moveBar(double dt, boolean reeling) {
        barVelocity += (reeling ? LIFT_ACCELERATION : -GRAVITY) * dt;
        barVelocity = clamp(barVelocity, -MAX_BAR_SPEED, MAX_BAR_SPEED);
        barPosition += barVelocity * dt;
        double half = barSize / 2;
        if (barPosition < half) {
            barPosition = half;
            barVelocity = -barVelocity * BOUNCE;
        } else if (barPosition > 1 - half) {
            barPosition = 1 - half;
            barVelocity = 0;
        }
    }

    private void moveFish(double dt) {
        double fishDt = dt * fish.getRarity().getSpeedMultiplier();
        double move = 0;
        for (FishBehavior behavior : behaviors) {
            move += behavior.move(fishDt, fishPosition);
        }
        double before = fishPosition;
        fishPosition = clamp(fishPosition + move, 0, 1);
        lastFishMove = fishPosition - before;
    }

    private void updateProgress(double dt) {
        if (isFishInBar()) {
            progress += fish.getRarity().getFillPerSecond() * dt;
        } else {
            progress -= DRAIN_PER_SECOND * dt;
        }
        if (progress >= 1) {
            progress = 1;
            result = MinigameResult.CAUGHT;
        } else if (progress <= 0) {
            progress = 0;
            result = MinigameResult.ESCAPED;
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /** @return true if the fish is inside the line bar */
    public boolean isFishInBar() {
        return Math.abs(fishPosition - barPosition) <= barSize / 2;
    }

    /** @return the hooked fish */
    public Fish getFish() {
        return fish;
    }

    /** @return the fish's position, 0.0 (bottom) to 1.0 (top) */
    public double getFishPosition() {
        return fishPosition;
    }

    /** @return the centre of the line bar, 0.0 (bottom) to 1.0 (top) */
    public double getBarPosition() {
        return barPosition;
    }

    /** @return the bar's height as a share of the track */
    public double getBarSize() {
        return barSize;
    }

    /** @return the catch meter, 0.0 to 1.0 */
    public double getProgress() {
        return progress;
    }

    /** @return how far the fish moved in the last frame; a big value means it jolted */
    public double getLastFishMove() {
        return lastFishMove;
    }

    /** @return how the fight stands */
    public MinigameResult getResult() {
        return result;
    }
}
