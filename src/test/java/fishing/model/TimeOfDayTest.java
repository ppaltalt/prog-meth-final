package fishing.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeOfDayTest {

    @ParameterizedTest
    @CsvSource({
        "04:59, NIGHT", "05:00, DAWN", "07:59, DAWN", "08:00, DAY", "16:59, DAY",
        "17:00, DUSK", "19:59, DUSK", "20:00, NIGHT", "00:00, NIGHT", "23:59, NIGHT"
    })
    void mapsClockTimesToTimeOfDay(String clock, TimeOfDay expected) {
        assertEquals(expected, TimeOfDay.from(LocalTime.parse(clock)));
    }
}
