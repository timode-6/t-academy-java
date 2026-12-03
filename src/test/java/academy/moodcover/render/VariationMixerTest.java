package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VariationMixerTest {

    private static final double EPSILON = 1.0e-9;
    private static final Point POINT = new Point(1.0, 0.0);

    @Test
    @DisplayName("Применяет одну вариацию")
    void appliesSingleVariation() {
        Point result = VariationMixer.apply(POINT, List.of(new WeightedVariation(Variation.LINEAR, 1.0)));

        assertEquals(1.0, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Смешивает две вариации с одинаковыми весами")
    void mixesVariationsWithEqualWeights() {
        Point result = VariationMixer.apply(
                POINT,
                List.of(
                        new WeightedVariation(Variation.LINEAR, 1.0),
                        new WeightedVariation(Variation.SINUSOIDAL, 1.0)));

        assertEquals((1.0 + Math.sin(1.0)) / 2.0, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Учитывает разные веса вариаций")
    void mixesVariationsWithDifferentWeights() {
        Point result = VariationMixer.apply(
                POINT,
                List.of(
                        new WeightedVariation(Variation.LINEAR, 3.0),
                        new WeightedVariation(Variation.SINUSOIDAL, 1.0)));

        assertEquals((3.0 + Math.sin(1.0)) / 4.0, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Отклоняет null вместо точки")
    void rejectsNullPoint() {
        assertThrows(
                IllegalArgumentException.class,
                () -> VariationMixer.apply(null, List.of(new WeightedVariation(Variation.LINEAR, 1.0))));
    }

    @Test
    @DisplayName("Отклоняет null вместо списка вариаций")
    void rejectsNullVariations() {
        assertThrows(IllegalArgumentException.class, () -> VariationMixer.apply(POINT, null));
    }

    @Test
    @DisplayName("Отклоняет пустой список вариаций")
    void rejectsEmptyVariations() {
        assertThrows(IllegalArgumentException.class, () -> VariationMixer.apply(POINT, List.of()));
    }

    @Test
    @DisplayName("Отклоняет null внутри списка вариаций")
    void rejectsNullVariation() {
        assertThrows(
                IllegalArgumentException.class,
                () -> VariationMixer.apply(
                        POINT, java.util.Arrays.asList(new WeightedVariation(Variation.LINEAR, 1.0), null)));
    }
}
