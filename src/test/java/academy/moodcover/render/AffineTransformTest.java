package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AffineTransformTest {

    private static final double EPSILON = 1e-9;

    @Test
    @DisplayName("Преобразует точку по формуле")
    void appliesTransformCorrectly() {
        AffineTransform transform = new AffineTransform(1, 2, 3, 4, 5, 6);

        Point result = transform.apply(new Point(1, -1));

        assertEquals(2.0, result.x(), EPSILON);
        assertEquals(5.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Нулевые коэффициенты возвращают точку с координатами смещения")
    void zeroCoefficientsReturnTranslation() {
        AffineTransform transform = new AffineTransform(0, 0, 3, 0, 0, -6);

        Point result = transform.apply(new Point(100, 200));

        assertEquals(3.0, result.x(), EPSILON);
        assertEquals(-6.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Единичное преобразование не меняет точку")
    void identityTransformPreservesPoint() {
        AffineTransform transform = new AffineTransform(1, 0, 0, 0, 1, 0);

        Point point = new Point(7, -3);
        Point result = transform.apply(point);

        assertEquals(point.x(), result.x(), EPSILON);
        assertEquals(point.y(), result.y(), EPSILON);
    }
}
