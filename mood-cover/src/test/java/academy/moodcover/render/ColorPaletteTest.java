package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ColorPaletteTest {

    private static final int FIRST_INDEX = 0;
    private static final int MIDDLE_INDEX = 128;
    private static final int LAST_INDEX = 255;

    @Test
    @DisplayName("Создаёт стандартную тёплую палитру")
    void createsDefaultWarmPalette() {
        ColorPalette palette = new ColorPalette(Palette.WARM);

        assertEquals(0x000000, palette.getColor(FIRST_INDEX));
        assertEquals(0xDC5114, palette.getColor(MIDDLE_INDEX));
        assertEquals(0xFFFFC8, palette.getColor(LAST_INDEX));
    }

    @Test
    @DisplayName("Возвращает цвет для первого индекса")
    void returnsFirstColor() {
        ColorPalette palette = new ColorPalette(Palette.WARM);

        assertEquals(0x000000, palette.getColor(FIRST_INDEX));
    }

    @Test
    @DisplayName("Возвращает цвет для последнего индекса")
    void returnsLastColor() {
        ColorPalette palette = new ColorPalette(Palette.WARM);

        assertEquals(0xFFFFC8, palette.getColor(LAST_INDEX));
    }

    @Test
    @DisplayName("Возвращает ожидаемый цвет для среднего индекса")
    void returnsMiddleColor() {
        ColorPalette palette = new ColorPalette(Palette.WARM);

        assertEquals(0xDC5114, palette.getColor(MIDDLE_INDEX));
    }

    @Test
    @DisplayName("Ограничивает индекс за пределами палитры")
    void clampsIndex() {
        ColorPalette palette = new ColorPalette(Palette.WARM);

        assertEquals(palette.getColor(FIRST_INDEX), palette.getColor(-1));
        assertEquals(palette.getColor(LAST_INDEX), palette.getColor(256));
    }

    @Test
    @DisplayName("Возвращает одинаковый цвет при повторном обращении")
    void returnsSameColorForSameIndex() {
        ColorPalette palette = new ColorPalette(Palette.WARM);

        int firstResult = palette.getColor(MIDDLE_INDEX);
        int secondResult = palette.getColor(MIDDLE_INDEX);

        assertEquals(firstResult, secondResult);
    }

    @Test
    @DisplayName("Создаёт все пять палитр с ожидаемыми цветами")
    void createsAllPalettes() {
        Map<Palette, Integer> expectedMiddleColors = Map.of(
                Palette.WARM, 0xDC5114,
                Palette.COLD, 0x158DC8,
                Palette.NEON, 0xFD0279,
                Palette.PASTEL, 0xF0AAB4,
                Palette.MONO, 0x797979);

        for (Map.Entry<Palette, Integer> entry : expectedMiddleColors.entrySet()) {
            ColorPalette palette = new ColorPalette(entry.getKey());

            assertEquals(
                    entry.getValue(),
                    palette.getColor(MIDDLE_INDEX),
                    "Неверный средний цвет палитры " + entry.getKey());
        }
    }

    @Test
    @DisplayName("Разные палитры создают разные цвета")
    void palettesProduceDifferentColors() {
        ColorPalette warm = new ColorPalette(Palette.WARM);
        ColorPalette cold = new ColorPalette(Palette.COLD);
        ColorPalette neon = new ColorPalette(Palette.NEON);
        ColorPalette pastel = new ColorPalette(Palette.PASTEL);
        ColorPalette mono = new ColorPalette(Palette.MONO);

        assertNotEquals(warm.getColor(MIDDLE_INDEX), cold.getColor(MIDDLE_INDEX));
        assertNotEquals(warm.getColor(MIDDLE_INDEX), neon.getColor(MIDDLE_INDEX));
        assertNotEquals(warm.getColor(MIDDLE_INDEX), pastel.getColor(MIDDLE_INDEX));
        assertNotEquals(warm.getColor(MIDDLE_INDEX), mono.getColor(MIDDLE_INDEX));
    }

    @Test
    @DisplayName("Отклоняет null вместо палитры")
    void rejectsNullPalette() {
        assertThrows(IllegalArgumentException.class, () -> new ColorPalette(null));
    }

    @Test
    @DisplayName("Разбирает название палитры без учёта регистра")
    void parsesPaletteName() {
        assertEquals(Palette.NEON, Palette.parse("neon"));
        assertEquals(Palette.COLD, Palette.parse("COLD"));
        assertEquals(Palette.PASTEL, Palette.parse(" Pastel "));
    }

    @Test
    @DisplayName("Отклоняет неизвестное название палитры")
    void rejectsUnknownPalette() {
        assertThrows(IllegalArgumentException.class, () -> Palette.parse("unknown"));
    }

    @Test
    @DisplayName("Отклоняет пустое название палитры")
    void rejectsBlankPaletteName() {
        assertThrows(IllegalArgumentException.class, () -> Palette.parse("   "));
    }

    @Test
    @DisplayName("Отклоняет null вместо названия палитры")
    void rejectsNullPaletteName() {
        assertThrows(IllegalArgumentException.class, () -> Palette.parse(null));
    }
}
