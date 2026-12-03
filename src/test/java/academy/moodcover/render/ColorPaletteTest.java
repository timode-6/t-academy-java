package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ColorPaletteTest {

    private static final int FIRST_INDEX = 0;
    private static final int MIDDLE_INDEX = 128;
    private static final int LAST_INDEX = 255;

    @Test
    @DisplayName("Создаёт стандартную тёплую палитру")
    void createsDefaultWarmPalette() {
        ColorPalette palette = new ColorPalette();

        assertEquals(0x000000, palette.getColor(FIRST_INDEX));
        assertEquals(0xDC5114, palette.getColor(MIDDLE_INDEX));
        assertEquals(0xFFFFC8, palette.getColor(LAST_INDEX));
    }

    @Test
    @DisplayName("Возвращает цвет для первого индекса")
    void returnsFirstColor() {
        ColorPalette palette = new ColorPalette();

        assertEquals(0x000000, palette.getColor(FIRST_INDEX));
    }

    @Test
    @DisplayName("Возвращает цвет для последнего индекса")
    void returnsLastColor() {
        ColorPalette palette = new ColorPalette();

        assertEquals(0xFFFFC8, palette.getColor(LAST_INDEX));
    }

    @Test
    @DisplayName("Возвращает ожидаемый цвет для среднего индекса")
    void returnsMiddleColor() {
        ColorPalette palette = new ColorPalette();

        assertEquals(0xDC5114, palette.getColor(MIDDLE_INDEX));
    }

    @Test
    @DisplayName("Ограничивает индекс за пределами палитры")
    void clampsIndex() {
        ColorPalette palette = new ColorPalette();

        assertEquals(palette.getColor(FIRST_INDEX), palette.getColor(-1));
        assertEquals(palette.getColor(LAST_INDEX), palette.getColor(256));
    }

    @Test
    @DisplayName("Возвращает одинаковый цвет при повторном обращении")
    void returnsSameColorForSameIndex() {
        ColorPalette palette = new ColorPalette();

        int firstResult = palette.getColor(MIDDLE_INDEX);
        int secondResult = palette.getColor(MIDDLE_INDEX);

        assertEquals(firstResult, secondResult);
    }
}
