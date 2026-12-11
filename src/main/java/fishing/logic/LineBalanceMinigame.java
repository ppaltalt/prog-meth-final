package fishing.logic;

import fishing.model.behavior.FishAppearance;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.GhostClone;
import fishing.model.fish.Fish;

import java.util.ArrayList;

/**
 * The fishing minigame. The fish moves up and down a vertical track and the player holds
 * the left mouse button to move the Catch Zone up (it falls when the button is let go).
 * The progress bar fills while the fish is inside the Catch Zone and goes down when it's outside.
 * A full progress bar catches the fish. If the time runs out the fish swims away.
 * SPACE shocks the fish: it adds a big chunk of progress, but only if the fish is in the
 * Catch Zone, and then it has a 3 second cooldown.
 * Positions go from 0.0 (bottom) to 1.0 (top).
 */
public class LineBalanceMinigame {
    /** How full the progress bar is at the start. */
    public static final double START_PROGRESS = 0.30;
    /** How much the progress bar goes down per second when the fish is outside the Catch Zone. */
    public static final double DRAIN_RATE = 0.10;
    /** How fast the Catch Zone speeds up when the mouse is held. */
    public static final double LIFT = 3.0;
    /** How fast the Catch Zone falls when the mouse is not held. */
    public static final double GRAVITY = 2.5;
    /** The Catch Zone can't go faster than this. */
    public static final double MAX_SPEED = 1.2;
    /** How long the player has to catch the fish, in seconds. */
    public static final double TIME_LIMIT = 20.0;
    /** How much progress a shock adds. */
    public static final double SHOCK_BOOST = 0.20;
    /** Seconds the player has to wait between shocks. */
    public static final double SHOCK_COOLDOWN = 3.0;

    private Fish fish;
    private ArrayList<FishBehavior> behaviors;
    private double barSize;

    private double fishPosition = 0.5;
    private double barPosition = 0.5;
    private double barSpeed = 0;
    private double progress = START_PROGRESS;
    private double timeLeft = TIME_LIMIT;
    private double shockCooldown = 0;
    private boolean caught = false;
    private boolean escaped = false;

    /**
     * Starts a fight with a fish.
     *
     * @param fish the hooked fish (its rarity decides the Catch Zone size and the fish's speed)
     * @param behaviors how the fish moves
     */
    public LineBalanceMinigame(Fish fish, ArrayList<FishBehavior> behaviors) {
        this.fish = fish;
        this.behaviors = behaviors;
        barSize = fish.getRarity().getBarSize();
    }

    /**
     * Runs one frame of the minigame. Does nothing once the fight is over.
     *
     * @param dt time since the last frame in seconds
     * @param mouseHeld true if the player is holding the left mouse button
     */
    public void update(double dt, boolean mouseHeld) {
        if (isOver()) {
            return;
        }
        timeLeft -= dt;
        if (timeLeft < 0) {
            timeLeft = 0;
        }
        shockCooldown -= dt;
        if (shockCooldown < 0) {
            shockCooldown = 0;
        }
        moveBar(dt, mouseHeld);
        moveFish(dt);

        if (isFishInBar()) {
            progress += fish.getRarity().getFillRate() * dt;
        } else {
            progress -= DRAIN_RATE * dt;
        }
        if (progress < 0) {
            progress = 0;
        }
        if (progress >= 1) {
            progress = 1;
            caught = true;
        } else if (timeLeft <= 0) {
            escaped = true;
        }
    }

    /**
     * Shocks the fish. The shock is used up even when the fish is outside the Catch Zone,
     * but then it adds nothing.
     *
     * @return true if the shock was used, false if it is still cooling down or the fight is over
     */
    public boolean shock() {
        if (!canShock()) {
            return false;
        }
        shockCooldown = SHOCK_COOLDOWN;
        if (isFishInBar()) {
            progress += SHOCK_BOOST;
            if (progress >= 1) {
                progress = 1;
                caught = true;
            }
        }
        return true;
    }

    private void moveBar(double dt, boolean mouseHeld) {
        if (mouseHeld) {
            barSpeed += LIFT * dt;
        } else {
            barSpeed -= GRAVITY * dt;
        }
        if (barSpeed > MAX_SPEED) {
            barSpeed = MAX_SPEED;
        }
        if (barSpeed < -MAX_SPEED) {
            barSpeed = -MAX_SPEED;
        }
        barPosition += barSpeed * dt;

        double half = barSize / 2;
        if (barPosition < half) {
            barPosition = half;
            barSpeed = -barSpeed * 0.3;
        }
        if (barPosition > 1 - half) {
            barPosition = 1 - half;
            barSpeed = 0;
        }
    }

    private void moveFish(double dt) {
        double fishDt = dt * fish.getRarity().getSpeed();
        double total = 0;
        for (FishBehavior behavior : behaviors) {
            total += behavior.move(fishDt, fishPosition);
        }
        fishPosition += total;
        if (fishPosition < 0) {
            fishPosition = 0;
        }
        if (fishPosition > 1) {
            fishPosition = 1;
        }
    }

    /**
     * Checks if the fish is inside the Catch Zone.
     *
     * @return true if the fish is in the Catch Zone
     */
    public boolean isFishInBar() {
        return Math.abs(fishPosition - barPosition) <= barSize / 2;
    }

    /**
     * Checks if the shock can be used right now.
     *
     * @return true if the cooldown is over and the fight is still going
     */
    public boolean canShock() {
        return !isOver() && shockCooldown <= 0;
    }

    /**
     * Checks if the progress bar is full.
     *
     * @return true if the fish was caught
     */
    public boolean isCaught() {
        return caught;
    }

    /**
     * Checks if the time ran out.
     *
     * @return true if the fish swam away
     */
    public boolean isEscaped() {
        return escaped;
    }

    /**
     * Checks if the fight has ended either way.
     *
     * @return true if caught or escaped
     */
    public boolean isOver() {
        return caught || escaped;
    }

    /**
     * Gets how see-through the fish should be drawn. Behaviours like HidingBehavior change this.
     *
     * @return the opacity, 0.0 to 1.0
     */
    public double getFishOpacity() {
        double opacity = 1.0;
        for (FishBehavior behavior : behaviors) {
            if (behavior instanceof FishAppearance) {
                FishAppearance appearance = (FishAppearance) behavior;
                if (appearance.getOpacity() < opacity) {
                    opacity = appearance.getOpacity();
                }
            }
        }
        return opacity;
    }

    /**
     * Gets the clones to draw, from behaviours like TrickingBehavior.
     *
     * @return the clones, empty if there are none
     */
    public ArrayList<GhostClone> getGhostClones() {
        ArrayList<GhostClone> clones = new ArrayList<>();
        for (FishBehavior behavior : behaviors) {
            if (behavior instanceof FishAppearance) {
                FishAppearance appearance = (FishAppearance) behavior;
                clones.addAll(appearance.getGhostClones());
            }
        }
        return clones;
    }

    /**
     * Gets the hooked fish.
     *
     * @return the fish
     */
    public Fish getFish() {
        return fish;
    }

    /**
     * Gets the fish's position on the track.
     *
     * @return the position, 0.0 to 1.0
     */
    public double getFishPosition() {
        return fishPosition;
    }

    /**
     * Gets the middle of the Catch Zone.
     *
     * @return the Catch Zone position, 0.0 to 1.0
     */
    public double getBarPosition() {
        return barPosition;
    }

    /**
     * Gets the height of the Catch Zone.
     *
     * @return the Catch Zone size
     */
    public double getBarSize() {
        return barSize;
    }

    /**
     * Gets how full the progress bar is.
     *
     * @return the progress, 0.0 to 1.0
     */
    public double getProgress() {
        return progress;
    }

    /**
     * Gets how many seconds are left before the fish swims away.
     *
     * @return the time left
     */
    public double getTimeLeft() {
        return timeLeft;
    }

    /**
     * Gets how many seconds until the shock can be used again.
     *
     * @return the cooldown left, 0 when it's ready
     */
    public double getShockCooldown() {
        return shockCooldown;
    }
}
