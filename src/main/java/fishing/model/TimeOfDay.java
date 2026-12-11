package fishing.model;

import java.time.LocalTime;

/**
 * The three time periods of the game. They come from the computer's clock.
 * Day is 6:00-11:59, Afternoon is 12:00-17:59 and Night is 18:00-5:59.
 */
public enum TimeOfDay {
    /** 6:00 to 11:59. */
    DAY("Day"),
    /** 12:00 to 17:59. */
    AFTERNOON("Afternoon"),
    /** 18:00 to 5:59. */
    NIGHT("Night");

    private String displayName;

    TimeOfDay(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Gets the name shown on screen.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts a clock time into a time period.
     *
     * @param time the clock time
     * @return the time period it belongs to
     */
    public static TimeOfDay fromTime(LocalTime time) {
        int hour = time.getHour();
        if (hour >= 6 && hour < 12) {
            return DAY;
        } else if (hour >= 12 && hour < 18) {
            return AFTERNOON;
        } else {
            return NIGHT;
        }
    }
}
