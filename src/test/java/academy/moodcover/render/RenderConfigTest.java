package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.moodcover.support.RenderFixtures;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RenderConfigTest {

    private static final int VALID_WIDTH = 1920;
    private static final int VALID_HEIGHT = 1080;
    private static final int INVALID_DIMENSION = 0;
    private static final int NEGATIVE_DIMENSION = -1;
    private static final int OVERFLOW_DIMENSION = Integer.MAX_VALUE;
    private static final long VALID_ITERATIONS = 1000L;
    private static final long INVALID_ITERATIONS = 0L;
    private static final long NEGATIVE_ITERATIONS = -1L;
    private static final long SEED = 5L;

    @Test
    @DisplayName("Создаёт конфигурацию с корректными параметрами")
    void createsConfigWithValidParameters() {
        assertDoesNotThrow(() -> createConfig(VALID_WIDTH, VALID_HEIGHT, VALID_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет нулевую ширину")
    void rejectsZeroWidth() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(INVALID_DIMENSION, VALID_HEIGHT, VALID_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет нулевую высоту")
    void rejectsZeroHeight() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(VALID_WIDTH, INVALID_DIMENSION, VALID_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет отрицательную ширину")
    void rejectsNegativeWidth() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(NEGATIVE_DIMENSION, VALID_HEIGHT, VALID_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет отрицательную высоту")
    void rejectsNegativeHeight() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(VALID_WIDTH, NEGATIVE_DIMENSION, VALID_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет нулевое количество итераций")
    void rejectsZeroIterations() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(VALID_WIDTH, VALID_HEIGHT, INVALID_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет отрицательное количество итераций")
    void rejectsNegativeIterations() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(VALID_WIDTH, VALID_HEIGHT, NEGATIVE_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет null вместо пути")
    void rejectsNullOutput() {
        assertThrows(
                IllegalArgumentException.class, () -> createConfig(VALID_WIDTH, VALID_HEIGHT, VALID_ITERATIONS, null));
    }

    @Test
    @DisplayName("Отклоняет null вместо списка аффинных преобразований")
    void rejectsNullAffines() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RenderConfig(
                        VALID_WIDTH,
                        VALID_HEIGHT,
                        VALID_ITERATIONS,
                        SEED,
                        Path.of("result.png"),
                        null,
                        RenderFixtures.defaultVariations(),
                        Palette.WARM,
                        1));
    }

    @Test
    @DisplayName("Отклоняет пустой список аффинных преобразований")
    void rejectsEmptyAffines() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RenderConfig(
                        VALID_WIDTH,
                        VALID_HEIGHT,
                        VALID_ITERATIONS,
                        SEED,
                        Path.of("result.png"),
                        List.of(),
                        RenderFixtures.defaultVariations(),
                        Palette.WARM,
                        1));
    }

    @Test
    @DisplayName("Отклоняет null вместо списка вариаций")
    void rejectsNullVariations() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RenderConfig(
                        VALID_WIDTH,
                        VALID_HEIGHT,
                        VALID_ITERATIONS,
                        SEED,
                        Path.of("result.png"),
                        RenderFixtures.sierpinskiAffines(),
                        null,
                        Palette.WARM,
                        1));
    }

    @Test
    @DisplayName("Отклоняет пустой список вариаций")
    void rejectsEmptyVariations() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RenderConfig(
                        VALID_WIDTH,
                        VALID_HEIGHT,
                        VALID_ITERATIONS,
                        SEED,
                        Path.of("result.png"),
                        RenderFixtures.sierpinskiAffines(),
                        List.of(),
                        Palette.WARM,
                        1));
    }

    @Test
    @DisplayName("Отклоняет размеры, вызывающие переполнение")
    void rejectsDimensionsCausingOverflow() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(OVERFLOW_DIMENSION, VALID_HEIGHT, VALID_ITERATIONS, Path.of("result.png")));
    }

    @Test
    @DisplayName("Принимает количество итераций больше прежнего лимита")
    void acceptsMoreThanPreviousIterationLimit() {
        assertDoesNotThrow(() -> createConfig(VALID_WIDTH, VALID_HEIGHT, 10_000_001L, Path.of("result.png")));
    }

    @Test
    @DisplayName("Отклоняет количество итераций, вызывающее переполнение")
    void rejectsIterationsCausingOverflow() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createConfig(VALID_WIDTH, VALID_HEIGHT, Long.MAX_VALUE, Path.of("result.png")));
    }

    @Test
    @DisplayName("Принимает изображение с количеством пикселей больше прежнего лимита")
    void acceptsMoreThanPreviousPixelLimit() {
        assertDoesNotThrow(() -> createConfig(2560, 1600, VALID_ITERATIONS, Path.of("result.png")));
    }

    private RenderConfig createConfig(int width, int height, long iterations, Path output) {
        return new RenderConfig(
                width,
                height,
                iterations,
                SEED,
                output,
                RenderFixtures.sierpinskiAffines(),
                RenderFixtures.defaultVariations(),
                Palette.WARM,
                1);
    }

    @Test
    @DisplayName("Отклоняет количество потоков выше допустимого предела")
    void rejectsExcessiveThreadCount() {
        assertThrows(IllegalArgumentException.class, () -> RenderConfig.validateThreads(100_000));
    }

    @Test
    @DisplayName("Принимает максимально допустимое количество потоков")
    void acceptsMaximumThreadCount() {
        assertDoesNotThrow(() -> RenderConfig.validateThreads(64));
    }
}
