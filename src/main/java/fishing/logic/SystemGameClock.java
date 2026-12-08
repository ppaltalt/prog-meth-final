package fishing.logic;

import fishing.model.TimeOfDay;

import java.time.LocalTime;

/**
 * Reads the time of day from the computer's clock.
 */
public class SystemGameClock implements GameClock {

    @Override
    public TimeOfDay getTimeOfDay() {
        return TimeOfDay.from(LocalTime.now());
    }
}
