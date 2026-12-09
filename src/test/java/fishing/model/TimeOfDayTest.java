package fishing.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeOfDayTest {

    @ParameterizedTest
    @CsvSource({
        "00:00, NIGHT", "05:59, NIGHT", "06:00, DAY", "11:59, DAY",
        "12:00, AFTERNOON", "17:59, AFTERNOON", "18:00, NIGHT", "23:59, NIGHT"
    })
    void mapsClockTimesToTimeOfDay(String clock, TimeOfDay expected) {
        assertEquals(expected, TimeOfDay.from(LocalTime.parse(clock)));
    }
}
