package fishing.model.behavior;

import java.util.Random;

/**
 * Every few seconds the fish suddenly jumps up or down.
 * It's more likely to jump towards the middle so it doesn't get stuck at the edge.
 */
public class JoltingBehavior implements FishBehavior {
    private double jumpSize;
    private double minWait;
    private double maxWait;
    private Random random;
    private double timeLeft;

    /**
     * Creates a jolting behaviour.
     *
     * @param jumpSize how far one jump moves the fish
     * @param minWait shortest time between jumps in seconds
     * @param maxWait longest time between jumps in seconds
     * @param random random number generator
     */
    public JoltingBehavior(double jumpSize, double minWait, double maxWait, Random random) {
        if (jumpSize <= 0 || minWait <= 0 || maxWait < minWait) {
            throw new IllegalArgumentException("Invalid jolting values");
        }
        this.jumpSize = jumpSize;
        this.minWait = minWait;
        this.maxWait = maxWait;
        this.random = random;
        timeLeft = randomWait();
    }

    @Override
    public double move(double dt, double position) {
        timeLeft -= dt;
        if (timeLeft > 0) {
            return 0;
        }
        timeLeft = randomWait();

        double chanceUp;
        if (position < 0.5) {
            chanceUp = 0.7;
        } else {
            chanceUp = 0.3;
        }
        if (random.nextDouble() < chanceUp) {
            return jumpSize;
        } else {
            return -jumpSize;
        }
    }

    private double randomWait() {
        return minWait + random.nextDouble() * (maxWait - minWait);
    }
}
