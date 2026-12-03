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
}
