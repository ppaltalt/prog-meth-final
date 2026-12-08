package fishing.logic;

import fishing.model.TimeOfDay;

import java.util.Objects;

/**
 * Always reports the time of day it was given. Used in tests, and in the demo mode
 * so night fish can be shown at any hour.
 */
public class FixedGameClock implements GameClock {

    private TimeOfDay timeOfDay;

    /**
     * @param timeOfDay the time of day to report
     */
    public FixedGameClock(TimeOfDay timeOfDay) {
        this.timeOfDay = Objects.requireNonNull(timeOfDay);
    }

    @Override
    public TimeOfDay getTimeOfDay() {
        return timeOfDay;
    }

    /**
     * @param timeOfDay the new time of day to report
     */
    public void setTimeOfDay(TimeOfDay timeOfDay) {
        this.timeOfDay = Objects.requireNonNull(timeOfDay);
    }
}
