package fishing.logic;

import fishing.model.fish.Fish;
import fishing.model.behavior.FishAppearance;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.GhostClone;

import java.util.ArrayList;
import java.util.List;

/**
 * The line-balance fight. The fish moves along a vertical track using its behaviours. The player
 * holds the left mouse button to push the catch zone up and lets go to let it sink. While the fish
 * is inside the zone the catch meter fills; while it is outside, the meter drains. If the fight
 * runs out of time the fish escapes.
 * <p>
 * SPACE shocks the fish: it adds a large chunk to the catch meter when the fish is in the catch
 * zone. The player can shock at any time, but a shock outside the zone is wasted, and either way
 * the shock then has a cooldown.
 * <p>
 * The catch meter can fall to zero without the fish escaping: only running out of time makes the
 * fish get away.
 * <p>
 * Positions run from 0.0 (bottom of the track) to 1.0 (top). This class has no drawing code,
 * so it can be tested on its own.
 */
public class LineBalanceMinigame {

    /** Catch meter at the start of a fight. */
    public static final double START_PROGRESS = 0.30;
    /** Share of the meter lost per second while the fish is outside the bar. */
    public static final double DRAIN_PER_SECOND = 0.10;
    /** How fast the bar speeds up while the mouse is held, in track units per second squared. */
    public static final double LIFT_ACCELERATION = 3.0;
    /** How fast the bar speeds up downward when the mouse is released. */
    public static final double GRAVITY = 2.5;
    /** The bar's top speed, in track units per second. */
    public static final double MAX_BAR_SPEED = 1.2;
    /** Share of its speed the bar keeps when it bounces off the bottom. */
    public static final double BOUNCE = 0.3;
    /** How long the player has to land the fish before it gets away. */
    public static final double FIGHT_SECONDS = 20.0;
    /** How much the catch meter gains from a successful shock. */
    public static final double SHOCK_BOOST = 0.20;
    /** Seconds between shocks. */
    public static final double SHOCK_COOLDOWN_SECONDS = 3.0;

    private final Fish fish;
    private final List<FishBehavior> behaviors;
    private final double barSize;

    private double fishPosition = 0.5;
    private double barPosition = 0.5;
    private double barVelocity;
    private double progress = START_PROGRESS;
    private double lastFishMove;
    private double timeLeft = FIGHT_SECONDS;
    private double shockCooldown;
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
     * @param reeling true while the left mouse button is held
     * @return how the fight stands after this frame
     */
    public MinigameResult update(double dt, boolean reeling) {
        if (result != MinigameResult.IN_PROGRESS) {
            return result;
        }
        timeLeft = Math.max(0, timeLeft - dt);
        shockCooldown = Math.max(0, shockCooldown - dt);
        moveBar(dt, reeling);
        moveFish(dt);
        updateProgress(dt);
        if (result == MinigameResult.IN_PROGRESS && timeLeft <= 0) {
            result = MinigameResult.ESCAPED;
        }
        return result;
    }

    /**
     * Shocks the fish. The shock is used up even if the fish is outside the catch zone, in which
     * case it adds nothing; that is the risk of shocking at the wrong moment.
     *
     * @return true if the shock was used, false if the fight is over or the cooldown is running
     */
    public boolean shock() {
        if (result != MinigameResult.IN_PROGRESS || shockCooldown > 0) {
            return false;
        }
        shockCooldown = SHOCK_COOLDOWN_SECONDS;
        if (isFishInBar()) {

            progress = Math.min(1.0, progress + SHOCK_BOOST);
            if (progress >= 1.0) {
                result = MinigameResult.CAUGHT;
            }
        }
        return true;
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
        } else if (progress < 0) {
            progress = 0;
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /** @return true if the fish is inside the line bar */
    public boolean isFishInBar() {
        return Math.abs(fishPosition - barPosition) <= barSize / 2;
    }

    /** @return true if the shock is ready to use right now */
    public boolean canShock() {
        return result == MinigameResult.IN_PROGRESS && shockCooldown <= 0;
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

    /** @return seconds left before the fish escapes */
    public double getTimeLeft() {
        return timeLeft;
    }

    /** @return seconds until the next shock is ready */
    public double getShockCooldown() {
        return shockCooldown;
    }

    /** @return how opaque the fish should be drawn, 0.0 to 1.0 */
    public double getFishOpacity() {
        double opacity = 1.0;
        for (FishBehavior behavior : behaviors) {
            if (behavior instanceof FishAppearance appearance) {
                opacity = Math.min(opacity, appearance.getOpacity());
            }
        }
        return opacity;
    }

    /** @return ghost copies to draw, each with its own offset and opacity; empty if none */
    public List<GhostClone> getGhostClones() {
        List<GhostClone> clones = new ArrayList<>();
        for (FishBehavior behavior : behaviors) {
            if (behavior instanceof FishAppearance appearance) {
                clones.addAll(appearance.getGhostClones());
            }
        }
        return List.copyOf(clones);
    }

    /** @return how the fight stands */
    public MinigameResult getResult() {
        return result;
    }
}
