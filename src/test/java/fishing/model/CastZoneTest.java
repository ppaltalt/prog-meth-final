package fishing.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CastZoneTest {

    @ParameterizedTest
    @CsvSource({"0.0, SHALLOW", "0.39, SHALLOW", "0.40, OPEN_WATER", "0.89, OPEN_WATER", "0.90, DEEP", "1.0, DEEP"})
    void powerPicksZone(double power, CastZone expected) {
        assertEquals(expected, CastZone.fromPower(power));
    }

    @Test
    void deepWaterBoostsOnlySuperRareAndSsr() {
        assertEquals(1.0, CastZone.DEEP.multiplierFor(Rarity.COMMON));
        assertEquals(1.0, CastZone.DEEP.multiplierFor(Rarity.RARE));
        assertEquals(1.5, CastZone.DEEP.multiplierFor(Rarity.SUPER_RARE));
        assertEquals(1.5, CastZone.DEEP.multiplierFor(Rarity.SSR));
    }

    @Test
    void shallowWaterHalvesSuperRareAndSsr() {
        assertEquals(0.5, CastZone.SHALLOW.multiplierFor(Rarity.SSR));
        assertEquals(1.0, CastZone.SHALLOW.multiplierFor(Rarity.COMMON));
    }

    @Test
    void deepWaterShortensTheWait() {
        assertEquals(0.7, CastZone.DEEP.getWaitMultiplier());
        assertEquals(1.0, CastZone.OPEN_WATER.getWaitMultiplier());
    }
}
