package fishing.model.behavior;

/**
 * A way a fish can move in the minigame. A fish can have more than one behaviour,
 * and the minigame adds all their moves together every frame.
 * Positions go from 0.0 (bottom of the bar) to 1.0 (top).
 */
public interface FishBehavior {
    /**
     * Works out how far the fish moves this frame.
     *
     * @param dt time since the last frame in seconds
     * @param position where the fish is now, 0.0 to 1.0
     * @return how much to move the fish (positive is up)
     */
    double move(double dt, double position);
}
