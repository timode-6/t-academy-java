package academy.moodcover.render;

/**
 * Цветовая палитра для окрашивания точек фрактала
 *
 * <p>Палитра содержит 256 цветов, полученных линейной интерполяцией между заданными опорными цветами. Это обеспечивает
 * плавные переходы между оттенками.
 */
public final class ColorPalette {

    private static final int SIZE = 256;
    private static final int CHANNEL_COUNT = 3;
    private static final int LAST_INDEX = SIZE - 1;

    private static final int[][] WARM_STOPS = {
        {0, 0, 0},
        {120, 20, 10},
        {220, 80, 20},
        {255, 180, 60},
        {255, 255, 200}
    };

    private static final int[][] COLD_STOPS = {
        {0, 0, 20},
        {0, 40, 120},
        {20, 140, 200},
        {120, 220, 255},
        {240, 255, 255}
    };

    private static final int[][] NEON_STOPS = {
        {10, 0, 30},
        {120, 0, 180},
        {255, 0, 120},
        {0, 220, 255},
        {255, 255, 0}
    };

    private static final int[][] PASTEL_STOPS = {
        {40, 30, 70},
        {180, 130, 180},
        {240, 170, 180},
        {180, 220, 220},
        {255, 245, 220}
    };

    private static final int[][] MONO_STOPS = {
        {0, 0, 0},
        {60, 60, 60},
        {120, 120, 120},
        {190, 190, 190},
        {255, 255, 255}
    };

    private final int[][] colors;

    public ColorPalette(Palette palette) {
        if (palette == null) {
            throw new IllegalArgumentException("Палитра не должна быть null");
        }

        this.colors = generatePalette(getStops(palette));
    }

    public int getColor(int index) {
        int safeIndex = Math.max(0, Math.min(LAST_INDEX, index));

        int red = colors[safeIndex][0];
        int green = colors[safeIndex][1];
        int blue = colors[safeIndex][2];

        return Rgb.pack(red, green, blue);
    }

    private int[][] getStops(Palette palette) {
        return switch (palette) {
            case WARM -> WARM_STOPS;
            case COLD -> COLD_STOPS;
            case NEON -> NEON_STOPS;
            case PASTEL -> PASTEL_STOPS;
            case MONO -> MONO_STOPS;
        };
    }

    /**
     * Формирует палитру путём линейной интерполяции между опорными цветами
     *
     * <p>Для каждой позиции определяется соответствующий участок палитры, после чего каждый цветовой компонент
     * вычисляется независимо на основе расстояния до соседних опорных цветов
     *
     * @param stops опорные цвета в виде массивов компонентов rgb
     * @return массив цветов с плавными переходами между оттенками
     */
    private int[][] generatePalette(int[][] stops) {
        int[][] palette = new int[SIZE][CHANNEL_COUNT];

        for (int i = 0; i < SIZE; i++) {
            double position = (double) i / LAST_INDEX;
            double scaledPosition = position * (stops.length - 1);

            int segment = Math.min((int) scaledPosition, stops.length - 2);
            double fraction = scaledPosition - segment;

            for (int channel = 0; channel < CHANNEL_COUNT; channel++) {
                palette[i][channel] = (int) Math.round(
                        stops[segment][channel] + fraction * (stops[segment + 1][channel] - stops[segment][channel]));
            }
        }

        return palette;
    }
}
