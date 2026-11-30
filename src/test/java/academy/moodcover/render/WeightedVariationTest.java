package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WeightedVariationTest {

    private static final double EPSILON = 1.0e-9;

    @Test
    @DisplayName("Создаёт вариацию с положительным весом")
    void createsValidVariation() {
        WeightedVariation variation = new WeightedVariation(Variation.SWIRL, 2.5);

        assertEquals(Variation.SWIRL, variation.variation());
        assertEquals(2.5, variation.weight(), EPSILON);
    }

    @Test
    @DisplayName("Отклоняет null вместо вариации")
    void rejectsNullVariation() {
        assertThrows(IllegalArgumentException.class, () -> new WeightedVariation(null, 1.0));
    }

    @Test
    @DisplayName("Отклоняет нулевой вес")
    void rejectsZeroWeight() {
        assertThrows(IllegalArgumentException.class, () -> new WeightedVariation(Variation.LINEAR, 0));
    }

    @Test
    @DisplayName("Отклоняет отрицательный вес")
    void rejectsNegativeWeight() {
        assertThrows(IllegalArgumentException.class, () -> new WeightedVariation(Variation.LINEAR, -1.0));
    }

    @Test
    @DisplayName("Отклоняет бесконечный и неопределённый вес")
    void rejectsNonFiniteWeight() {
        assertThrows(IllegalArgumentException.class, () -> new WeightedVariation(Variation.LINEAR, Double.NaN));

        assertThrows(
                IllegalArgumentException.class,
                () -> new WeightedVariation(Variation.LINEAR, Double.POSITIVE_INFINITY));
    }

    @Test
    @DisplayName("Разбирает название вариации без учёта регистра")
    void parsesVariationName() {
        WeightedVariation variation = WeightedVariation.parse("swirl", 1.5);

        assertEquals(Variation.SWIRL, variation.variation());
        assertEquals(1.5, variation.weight(), EPSILON);
    }

    @Test
    @DisplayName("Разбирает название с пробелами по краям")
    void parsesVariationNameWithWhitespace() {
        WeightedVariation variation = WeightedVariation.parse("  HEART  ", 1.0);

        assertEquals(Variation.HEART, variation.variation());
    }

    @Test
    @DisplayName("Отклоняет неизвестную вариацию")
    void rejectsUnknownVariation() {
        assertThrows(IllegalArgumentException.class, () -> WeightedVariation.parse("UNKNOWN", 1.0));
    }

    @Test
    @DisplayName("Отклоняет пустое название вариации")
    void rejectsBlankVariationName() {
        assertThrows(IllegalArgumentException.class, () -> WeightedVariation.parse("   ", 1.0));
    }

    @Test
    @DisplayName("Отклоняет null вместо названия")
    void rejectsNullVariationName() {
        assertThrows(IllegalArgumentException.class, () -> WeightedVariation.parse(null, 1.0));
    }
}
