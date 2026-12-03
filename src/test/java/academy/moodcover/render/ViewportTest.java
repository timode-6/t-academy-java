package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ViewportTest {

    private static final int WIDTH = 100;
    private static final int HEIGHT = 100;

    @Test
    @DisplayName("Преобразует минимальные координаты в пиксели")
    void convertsMinimumCoordinates() {
        Viewport viewport = new Viewport(WIDTH, HEIGHT, 0, 1, 0, 1);

        assertEquals(0, viewport.toPixelX(0));
        assertEquals(99, viewport.toPixelY(0));
    }

    @Test
    @DisplayName("Преобразует максимальные координаты в пиксели")
    void convertsMaximumCoordinates() {
        Viewport viewport = new Viewport(WIDTH, HEIGHT, 0, 1, 0, 1);

        assertEquals(99, viewport.toPixelX(1));
        assertEquals(0, viewport.toPixelY(1));
    }

    @Test
    @DisplayName("Преобразует центральную точку изображения")
    void convertsCenterCoordinates() {
        Viewport viewport = new Viewport(WIDTH, HEIGHT, 0, 1, 0, 1);

        assertEquals(50, viewport.toPixelX(0.5));
        assertEquals(49, viewport.toPixelY(0.5));
    }

    @Test
    @DisplayName("Сохраняет пропорции при преобразовании")
    void preservesAspectRatio() {
        Viewport viewport = new Viewport(200, 100, 0, 1, 0, 1);

        assertEquals(50, viewport.toPixelX(0));
        assertEquals(149, viewport.toPixelX(1));
        assertEquals(99, viewport.toPixelY(0));
        assertEquals(0, viewport.toPixelY(1));
    }

    @Test
    @DisplayName("Определяет попадание пикселя в изображение")
    void checksPixelBounds() {
        Viewport viewport = new Viewport(WIDTH, HEIGHT, 0, 1, 0, 1);

        assertTrue(viewport.contains(0, 0));
        assertTrue(viewport.contains(99, 99));
        assertFalse(viewport.contains(-1, 0));
        assertFalse(viewport.contains(100, 0));
        assertFalse(viewport.contains(0, -1));
        assertFalse(viewport.contains(0, 100));
    }

    @Test
    @DisplayName("Возвращает индекс пикселя")
    void calculatesPixelIndex() {
        Viewport viewport = new Viewport(WIDTH, HEIGHT, 0, 1, 0, 1);

        assertEquals(0, viewport.toPixelIndex(0, 0));
        assertEquals(105, viewport.toPixelIndex(5, 1));
        assertEquals(9999, viewport.toPixelIndex(99, 99));
    }

    @Test
    @DisplayName("Отклоняет координаты за пределами изображения")
    void rejectsInvalidPixelCoordinates() {
        Viewport viewport = new Viewport(WIDTH, HEIGHT, 0, 1, 0, 1);

        assertThrows(IllegalArgumentException.class, () -> viewport.toPixelIndex(-1, 0));

        assertThrows(IllegalArgumentException.class, () -> viewport.toPixelIndex(100, 0));
    }

    @Test
    @DisplayName("Отклоняет некорректные размеры изображения")
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Viewport(0, HEIGHT, 0, 1, 0, 1));

        assertThrows(IllegalArgumentException.class, () -> new Viewport(WIDTH, -1, 0, 1, 0, 1));
    }

    @Test
    @DisplayName("Отклоняет некорректные границы области")
    void rejectsInvalidBounds() {
        assertThrows(IllegalArgumentException.class, () -> new Viewport(WIDTH, HEIGHT, 1, 1, 0, 1));

        assertThrows(IllegalArgumentException.class, () -> new Viewport(WIDTH, HEIGHT, 0, 1, 2, 1));
    }

    @Test
    @DisplayName("Отклоняет бесконечные и неопределённые границы")
    void rejectsNonFiniteBounds() {
        assertThrows(IllegalArgumentException.class, () -> new Viewport(WIDTH, HEIGHT, Double.NaN, 1, 0, 1));

        assertThrows(
                IllegalArgumentException.class, () -> new Viewport(WIDTH, HEIGHT, 0, Double.POSITIVE_INFINITY, 0, 1));
    }
}
