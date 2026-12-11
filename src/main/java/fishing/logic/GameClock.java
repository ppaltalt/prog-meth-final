package fishing.logic;

import fishing.model.TimeOfDay;

import java.time.LocalTime;

/**
 * Tells the game what time period it is, from the computer's clock.
 * The tests can set a fixed time period so their results don't depend on when they run.
 */
public class GameClock {
    private TimeOfDay fixedTime;

    /**
     * Creates a clock that reads the computer's clock.
     */
    public GameClock() {
    }

    /**
     * Gets the time period, from the computer's clock unless a fixed time was set.
     *
     * @return the time period
     */
    public TimeOfDay getTimeOfDay() {
        if (fixedTime != null) {
            return fixedTime;
        }
        return TimeOfDay.fromTime(LocalTime.now());
    }

    /**
     * Sets a fixed time period. Pass null to go back to the computer's clock. Used by the tests.
     *
     * @param fixedTime the time period to use, or null
     */
    public void setFixedTime(TimeOfDay fixedTime) {
        this.fixedTime = fixedTime;
    }
}
