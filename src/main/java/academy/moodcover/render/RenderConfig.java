package academy.moodcover.render;

import java.nio.file.Path;
import java.util.List;

/**
 * Неизменяемая конфигурация генерации фрактального изображения
 *
 * <p>Параметры проверяются при создании конфигурации Списки преобразований копируются для защиты от внешних изменений
 *
 * @param width ширина изображения в пикселях
 * @param height высота изображения в пикселях
 * @param iterations количество итераций без учёта прогрева
 * @param seed начальное значение генератора случайных чисел
 * @param output путь к выходному PNG-файлу
 * @param affines список аффинных преобразований
 * @param variations список вариаций с соответствующими весами
 */
public record RenderConfig(
        int width,
        int height,
        long iterations,
        long seed,
        Path output,
        List<AffineTransform> affines,
        List<WeightedVariation> variations,
        Palette palette,
        int threads) {

    public RenderConfig {
        validateDimensions(width, height);
        if (threads <= 0) {
            throw new IllegalArgumentException("Число потоков (threads) должно быть положительным");
        }
        validateIterations(iterations);
        validateOutput(output);
        validateAffines(affines);
        validateVariations(variations);
        validatePalette(palette);
        validateImageSize(width, height);

        affines = List.copyOf(affines);
        variations = List.copyOf(variations);
    }

    private static void validateDimensions(int width, int height) {
        if (width <= 0) {
            throw new IllegalArgumentException("Ширина (width) должна быть положительной");
        }
        if (height <= 0) {
            throw new IllegalArgumentException("Высота (height) должна быть положительной");
        }
    }

    /**
     * Проверяет допустимость количества итераций
     *
     * <p>Дополнительно проверяется, что прибавление прогревочных итераций не приведёт к переполнению типа long
     *
     * @param iterations количество основных итераций
     * @throws IllegalArgumentException если количество итераций некорректно
     */
    private static void validateIterations(long iterations) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("Количество итераций (iterations) должно быть положительным");
        }

        try {
            Math.addExact(iterations, FractalRenderer.WARMUP_ITERATIONS);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Количество итераций слишком велико", exception);
        }
    }

    private static void validateOutput(Path output) {
        if (output == null) {
            throw new IllegalArgumentException("Путь к выходному файлу не должен быть null");
        }

        if (output.getFileName() == null
                || !output.getFileName().toString().toLowerCase().endsWith(".png")) {
            throw new IllegalArgumentException("Выходной файл (output) должен иметь расширение .png");
        }
    }

    private static void validateAffines(List<AffineTransform> affines) {
        if (affines == null || affines.isEmpty()) {
            throw new IllegalArgumentException("Список аффинных преобразований (affineParams) не должен быть пустым");
        }
    }

    private static void validateVariations(List<WeightedVariation> variations) {
        if (variations == null || variations.isEmpty()) {
            throw new IllegalArgumentException("Список вариаций (functions) не должен быть пустым");
        }
    }

    private static void validatePalette(Palette palette) {
        if (palette == null) {
            throw new IllegalArgumentException("Палитра не должна быть null");
        }
    }

    private static void validateImageSize(int width, int height) {
        try {
            Math.multiplyExact(width, height);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Размер изображения слишком большой", exception);
        }
    }
}
