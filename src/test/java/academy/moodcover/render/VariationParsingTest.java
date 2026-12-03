package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class VariationParsingTest {

    @Test
    void parsesNames() {
        assertEquals(Variation.SWIRL, Variation.parse("swirl"));
        assertEquals(Variation.SWIRL, Variation.parse("SWIRL"));
        assertEquals(Variation.HEART, Variation.parse("  HEART  "));
    }

    @Test
    void rejectsInvalidNames() {
        assertThrows(IllegalArgumentException.class, () -> Variation.parse("UNKNOWN"));
        assertThrows(IllegalArgumentException.class, () -> Variation.parse(" "));
        assertThrows(IllegalArgumentException.class, () -> Variation.parse(null));
    }
}
