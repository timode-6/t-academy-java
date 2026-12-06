package academy.moodcover.render;

import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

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
 * @param gamma коэффициент гамма-коррекции
 * @param symmetryLevel порядок вращательной симметрии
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
        int threads,
        double gamma,
        int symmetryLevel) {

    private static final int MAX_THREADS = 64;
    public static final double DEFAULT_GAMMA = 1.0;
    public static final int DEFAULT_SYMMETRY_LEVEL = 1;

    private static final int MAX_SYMMETRY_LEVEL = 64;

    public RenderConfig {
        validateParameters(width, height, iterations, threads, output);

        if (output == null) {
            throw new IllegalArgumentException("Путь к выходному файлу не должен быть null");
        }

        validateAffines(affines);
        validateVariations(variations);
        validatePalette(palette);
        validateEffects(gamma, symmetryLevel);

        affines = List.copyOf(affines);
        variations = List.copyOf(variations);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public RenderConfig(
            int width,
            int height,
            long iterations,
            long seed,
            Path output,
            List<AffineTransform> affines,
            List<WeightedVariation> variations,
            Palette palette,
            int threads) {
        this(
                width,
                height,
                iterations,
                seed,
                output,
                affines,
                variations,
                palette,
                threads,
                DEFAULT_GAMMA,
                DEFAULT_SYMMETRY_LEVEL);
    }

    /**
     * Создаёт конфигурацию с другим количеством потоков и путём вывода.
     *
     * @param threads количество потоков
     * @param output путь к выходному PNG-файлу
     * @return новая конфигурация рендеринга
     */
    public RenderConfig withThreadsAndOutput(int threads, Path output) {
        return new RenderConfig(
                width, height, iterations, seed, output, affines, variations, palette, threads, gamma, symmetryLevel);
    }
    /**
     * Создаёт конфигурацию с другим seed и путём вывода.
     *
     * @param seed начальное значение генератора случайных чисел
     * @param output путь к выходному PNG-файлу
     * @return новая конфигурация рендеринга
     */
    public RenderConfig withSeedAndOutput(long seed, Path output) {
        return new RenderConfig(
                width, height, iterations, seed, output, affines, variations, palette, threads, gamma, symmetryLevel);
    }

    /**
     * Проверяет допустимое количество потоков рендеринга.
     *
     * @param threads количество потоков
     */
    public static void validateThreads(int threads) {
        if (threads <= 0) {
            throw new IllegalArgumentException("Число потоков (threads) должно быть положительным");
        }

        if (threads > MAX_THREADS) {
            throw new IllegalArgumentException("Число потоков (threads) не должно превышать " + MAX_THREADS);
        }
    }
    /**
     * Проверяет заданные параметры конфигурации.
     *
     * <p>Отсутствующие параметры не проверяются. Метод используется при загрузке JSON и при создании итоговой
     * конфигурации рендеринга.
     */
    public static void validateParameters(
            @Nullable Integer width,
            @Nullable Integer height,
            @Nullable Long iterations,
            @Nullable Integer threads,
            @Nullable Path output) {

        if (width != null && width <= 0) {
            throw new IllegalArgumentException("Ширина (width) должна быть положительной");
        }

        if (height != null && height <= 0) {
            throw new IllegalArgumentException("Высота (height) должна быть положительной");
        }

        if (threads != null) {
            validateThreads(threads);
        }

        if (iterations != null) {
            validateIterations(iterations);
        }

        if (output != null) {
            validateOutput(output);
        }

        if (width != null && height != null) {
            validateImageSize(width, height);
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
    /** Проверяет заданные параметры дополнительных эффектов. */
    public static void validateEffects(@Nullable Double gamma, @Nullable Integer symmetryLevel) {

        if (gamma != null && (!Double.isFinite(gamma) || gamma <= 0)) {
            throw new IllegalArgumentException("Гамма (gamma) должна быть конечным положительным числом");
        }

        if (symmetryLevel != null && (symmetryLevel < 1 || symmetryLevel > MAX_SYMMETRY_LEVEL)) {
            throw new IllegalArgumentException(
                    "Уровень симметрии (symmetryLevel) должен быть от 1 до " + MAX_SYMMETRY_LEVEL);
        }
    }
}
