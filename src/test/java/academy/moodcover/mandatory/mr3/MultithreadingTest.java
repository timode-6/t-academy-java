package academy.moodcover.mandatory.mr3;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.moodcover.render.FractalRenderer;
import academy.moodcover.render.Palette;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.support.CliRunner;
import academy.moodcover.support.RenderFixtures;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: многопоточность и benchmark. */
@DisplayName("MR3. Многопоточность и benchmark")
class MultithreadingTest {

    private static final int WIDTH = 160;
    private static final int HEIGHT = 120;
    private static final long ITERATIONS = 20_001;
    private static final long SEED = 5L;
    private static final int PARALLEL_THREADS = 4;
    private static final int REPEAT_COUNT = 5;
    private static final int RGB_MASK = 0xFFFFFF;

    @TempDir
    Path tempDir;

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads) {
        FractalRenderer renderer = new FractalRenderer();

        BufferedImage image = renderer.render(createConfig(threads));

        assertEquals(WIDTH, image.getWidth());
        assertEquals(HEIGHT, image.getHeight());

        boolean hasVisiblePixels = false;

        for (int pixel : getPixels(image)) {
            if ((pixel & RGB_MASK) != 0) {
                hasVisiblePixels = true;
                break;
            }
        }
        assertTrue(hasVisiblePixels, "Изображение не должно быть полностью чёрным");
    }

    @Test
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions() {
        FractalRenderer renderer = new FractalRenderer();
        RenderConfig config = createConfig(PARALLEL_THREADS);

        for (int i = 0; i < REPEAT_COUNT; i++) {
            assertDoesNotThrow(() -> renderer.render(config));
        }
    }

    @Test
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount() {
        FractalRenderer renderer = new FractalRenderer();
        RenderConfig config = createConfig(PARALLEL_THREADS);

        BufferedImage first = renderer.render(config);
        BufferedImage second = renderer.render(config);

        assertArrayEquals(getPixels(first), getPixels(second), "При одинаковых параметрах пиксели должны совпадать");
    }

    @Test
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts() throws IOException {
        Path reportPath = tempDir.resolve("benchmark.txt");

        CliRunner.Result result = CliRunner.run(
                "benchmark",
                "--width",
                "64",
                "--height",
                "48",
                "--iterations",
                "2000",
                "--seed",
                Long.toString(SEED),
                "--threads",
                "1,2,4,8",
                "--output",
                reportPath.toString());

        assertEquals(0, result.exitCode(), result.toString());
        assertTrue(Files.isRegularFile(reportPath), "Отчёт benchmark не создан");

        Set<Integer> expectedThreads = Set.of(1, 2, 4, 8);
        Set<Integer> actualThreads = new HashSet<>();

        for (String line : Files.readAllLines(reportPath)) {
            String trimmed = line.trim();

            if (!trimmed.matches("\\d+\\s+.*")) {
                continue;
            }

            String[] columns = trimmed.split("\\s+", 4);

            assertEquals(4, columns.length, "Некорректная строка отчёта: " + line);

            int threads = Integer.parseInt(columns[0]);
            double milliseconds = Double.parseDouble(columns[1]);

            assertTrue(columns[2].endsWith("x"), "Некорректный формат speedup");

            double speedup = Double.parseDouble(columns[2].substring(0, columns[2].length() - 1));

            assertTrue(expectedThreads.contains(threads), "Неожиданное число потоков");
            assertTrue(actualThreads.add(threads), "Повторная строка для " + threads);

            assertTrue(
                    Double.isFinite(milliseconds) && milliseconds > 0,
                    "Время рендеринга должно быть положительным и конечным");

            assertTrue(Double.isFinite(speedup) && speedup > 0, "Speedup должен быть положительным и конечным");

            if (threads == 1) {
                assertEquals("1.00x", columns[2]);
            }

            Path imagePath = Path.of(columns[3]);

            assertEquals(tempDir.resolve("benchmark-t" + threads + ".png"), imagePath);

            assertTrue(Files.isRegularFile(imagePath), "PNG не создан: " + imagePath);

            BufferedImage image = ImageIO.read(imagePath.toFile());

            assertNotNull(image, "Не удалось прочитать PNG: " + imagePath);
            assertEquals(64, image.getWidth());
            assertEquals(48, image.getHeight());
        }

        assertEquals(expectedThreads, actualThreads);
    }

    @Test
    @DisplayName("Рендер завершается, когда потоков больше, чем итераций")
    void rendersWithMoreThreadsThanIterations() {
        RenderConfig config = new RenderConfig(
                WIDTH,
                HEIGHT,
                3L,
                SEED,
                Path.of("test.png"),
                RenderFixtures.sierpinskiAffines(),
                RenderFixtures.defaultVariations(),
                Palette.WARM,
                8);

        FractalRenderer renderer = new FractalRenderer();

        BufferedImage image = assertDoesNotThrow(() -> renderer.render(config));

        assertEquals(WIDTH, image.getWidth());
        assertEquals(HEIGHT, image.getHeight());
    }

    private RenderConfig createConfig(int threads) {
        return new RenderConfig(
                WIDTH,
                HEIGHT,
                ITERATIONS,
                SEED,
                Path.of("test.png"),
                RenderFixtures.sierpinskiAffines(),
                RenderFixtures.defaultVariations(),
                Palette.WARM,
                threads);
    }

    private int[] getPixels(BufferedImage image) {
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }
}
