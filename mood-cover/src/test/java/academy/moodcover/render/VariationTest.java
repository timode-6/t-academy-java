package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VariationTest {

    private static final double EPSILON = 1.0e-9;
    private static final Point TEST_POINT = new Point(1.0, 0.0);
    private static final Point ORIGIN = new Point(0.0, 0.0);

    @Test
    @DisplayName("Линейная вариация сохраняет координаты")
    void appliesLinearVariation() {
        Point result = Variation.LINEAR.apply(TEST_POINT);

        assertEquals(1.0, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Синусоидальная вариация вычисляет синусы координат")
    void appliesSinusoidalVariation() {
        Point result = Variation.SINUSOIDAL.apply(TEST_POINT);

        assertEquals(Math.sin(1.0), result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Сферическая вариация вычисляет координаты")
    void appliesSphericalVariation() {
        Point result = Variation.SPHERICAL.apply(TEST_POINT);

        assertEquals(1.0, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Вихревая вариация вычисляет координаты")
    void appliesSwirlVariation() {
        Point result = Variation.SWIRL.apply(TEST_POINT);

        assertEquals(Math.sin(1.0), result.x(), EPSILON);
        assertEquals(Math.cos(1.0), result.y(), EPSILON);
    }

    @Test
    @DisplayName("Вариация подковы вычисляет координаты")
    void appliesHorseshoeVariation() {
        Point result = Variation.HORSESHOE.apply(TEST_POINT);

        assertEquals(1.0, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Полярная вариация вычисляет координаты")
    void appliesPolarVariation() {
        Point result = Variation.POLAR.apply(TEST_POINT);

        assertEquals(0.5, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Вариация сердца вычисляет координаты")
    void appliesHeartVariation() {
        Point result = Variation.HEART.apply(TEST_POINT);

        assertEquals(1.0, result.x(), EPSILON);
        assertEquals(0.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Дисковая вариация вычисляет координаты")
    void appliesDiskVariation() {
        Point result = Variation.DISK.apply(TEST_POINT);

        assertEquals(0.0, result.x(), EPSILON);
        assertEquals(-0.5, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Все вариации возвращают конечные координаты в начале координат")
    void handlesOrigin() {
        for (Variation variation : Variation.values()) {
            Point result = variation.apply(ORIGIN);

            assertTrue(Double.isFinite(result.x()), variation.name());
            assertTrue(Double.isFinite(result.y()), variation.name());
        }
    }

    @Test
    @DisplayName("Все вариации возвращают конечные координаты для обычной точки")
    void returnsFiniteCoordinates() {
        Point point = new Point(0.7, -0.4);

        for (Variation variation : Variation.values()) {
            Point result = variation.apply(point);

            assertFalse(Double.isNaN(result.x()), variation.name());
            assertFalse(Double.isNaN(result.y()), variation.name());
            assertTrue(Double.isFinite(result.x()), variation.name());
            assertTrue(Double.isFinite(result.y()), variation.name());
        }
    }
}
