package academy.moodcover.render;

import java.nio.file.Path;
import java.util.List;

public record RenderConfig(
        int width,
        int height,
        long iterations,
        long seed,
        Path output,
        List<AffineTransform> affines,
        List<WeightedVariation> variations) {

    private static final long RENDERER_WARMUP_ITERATIONS = 20L;

    public RenderConfig {
        validateDimensions(width, height);
        validateIterations(iterations);
        validateOutput(output);
        validateAffines(affines);
        validateVariations(variations);
        validateImageSize(width, height);

        affines = List.copyOf(affines);
        variations = List.copyOf(variations);
    }

    private static void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Ширина и высота должны быть положительными");
        }
    }

    private static void validateIterations(long iterations) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("Количество итераций должно быть положительным");
        }

        try {
            Math.addExact(iterations, RENDERER_WARMUP_ITERATIONS);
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
            throw new IllegalArgumentException("Выходной файл должен иметь расширение .png");
        }
    }

    private static void validateAffines(List<AffineTransform> affines) {
        if (affines == null || affines.isEmpty()) {
            throw new IllegalArgumentException("Список аффинных преобразований не должен быть пустым");
        }
    }

    private static void validateVariations(List<WeightedVariation> variations) {
        if (variations == null || variations.isEmpty()) {
            throw new IllegalArgumentException("Список вариаций не должен быть пустым");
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
