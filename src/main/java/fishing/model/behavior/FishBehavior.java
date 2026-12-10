package fishing.model.behavior;

/**
 * One way a fish moves during the line-balance minigame.
 * <p>
 * A fish has one or more behaviours. Every frame the minigame asks each behaviour how far it moves
 * the fish and adds the answers up, so combining behaviours makes new movement patterns without new code.
 * Track positions run from 0.0 (bottom) to 1.0 (top).
 * <p>
 * Behaviour objects keep their own timers, so each fight gets new ones from
 * {@link fishing.model.fish.Fish#createBehaviors(java.util.Random)}.
 */
// @FunctionalInterface
public abstract class FishBehavior {

    /**
     * Moves the fish for one frame.
     *
     * @param dt seconds since the last frame, already sped up for the fish's rarity
     * @param position the fish's position on the track, 0.0 (bottom) to 1.0 (top)
     * @return how far this behaviour moves the fish; positive is up
     */
    abstract public double move(double dt, double position);
}
