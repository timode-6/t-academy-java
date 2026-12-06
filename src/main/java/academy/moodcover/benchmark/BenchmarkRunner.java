package academy.moodcover.benchmark;

import academy.moodcover.render.FractalRenderer;
import academy.moodcover.render.RenderConfig;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Измеряет производительность рендеринга при разном количестве потоков. */
public final class BenchmarkRunner {

    private static final Logger LOG = LoggerFactory.getLogger(BenchmarkRunner.class);
    private static final int MEASUREMENT_COUNT = 3;
    private static final double NANOS_PER_MILLISECOND = 1_000_000.0;

    private final FractalRenderer renderer = new FractalRenderer();

    private record Result(int threads, long medianNanos, Path imagePath) {}

    public void run(RenderConfig baseConfig, List<Integer> threadCounts, Path output) {
        List<Result> results = new ArrayList<>();

        for (int threads : threadCounts) {
            Path imagePath = createImagePath(output, threads);
            RenderConfig config = baseConfig.withThreadsAndOutput(threads, imagePath);

            results.add(measure(config));
        }

        writeReport(output, createReport(baseConfig, results));
    }

    private Result measure(RenderConfig config) {
        LOG.info("Benchmark: прогрев для {} потоков", config.threads());
        renderer.render(config);

        long[] durations = new long[MEASUREMENT_COUNT];

        for (int i = 0; i < durations.length; i++) {
            LOG.info("Benchmark: {} потоков, измерение {} из {}", config.threads(), i + 1, MEASUREMENT_COUNT);

            long start = System.nanoTime();
            BufferedImage image = renderer.render(config);
            durations[i] = System.nanoTime() - start;

            if (i == durations.length - 1) {
                renderer.save(image, config.output());
            }
        }

        Arrays.sort(durations);

        return new Result(config.threads(), durations[durations.length / 2], config.output());
    }

    private Path createImagePath(Path output, int threads) {
        Path fileName = output.getFileName();

        if (fileName == null) {
            throw new IllegalArgumentException("Некорректный путь к отчёту benchmark");
        }

        String name = fileName.toString();
        int extensionIndex = name.lastIndexOf('.');
        String baseName = extensionIndex > 0 ? name.substring(0, extensionIndex) : name;

        return output.resolveSibling(baseName + "-t" + threads + ".png");
    }

    private String createReport(RenderConfig config, List<Result> results) {
        long baselineNanos = results.stream()
                .filter(result -> result.threads() == 1)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Отсутствует результат однопоточного рендеринга"))
                .medianNanos();

        StringBuilder report = new StringBuilder();

        report.append("Benchmark рендеринга фрактального пламени\n\n");
        report.append("Размер изображения: ")
                .append(config.width())
                .append("x")
                .append(config.height())
                .append('\n');
        report.append("Количество итераций: ").append(config.iterations()).append('\n');
        report.append("Seed: ").append(config.seed()).append('\n');
        report.append("Палитра: ").append(config.palette()).append('\n');
        report.append("Аффинные преобразования: ").append(config.affines()).append('\n');
        report.append("Вариации: ").append(config.variations()).append('\n');

        report.append("\nМетодика измерения:\n");
        report.append("Один прогревочный запуск для каждого количества потоков.\n");
        report.append("Количество измеряемых запусков: ")
                .append(MEASUREMENT_COUNT)
                .append('\n');
        report.append("Результат — медиана времени выполнения render().\n");
        report.append("Сохранение PNG не входит в измеряемое время.\n");
        report.append("Speedup рассчитывается относительно одного потока.\n");
        report.append("Время включает однопоточное определение границ изображения ")
                .append("(до 100000 основных итераций и сортировка), ")
                .append("накопление, объединение гистограмм и тональную коррекцию.\n\n");
        report.append("Гамма: ").append(config.gamma()).append('\n');
        report.append("Уровень симметрии: ").append(config.symmetryLevel()).append('\n');

        report.append(String.format(Locale.ROOT, "%-10s %15s %12s  %s%n", "Потоки", "Время, мс", "Speedup", "PNG"));

        for (Result result : results) {
            double milliseconds = result.medianNanos() / NANOS_PER_MILLISECOND;
            double speedup = (double) baselineNanos / result.medianNanos();

            report.append(String.format(
                    Locale.ROOT,
                    "%-10d %15.3f %11.2fx  %s%n",
                    result.threads(),
                    milliseconds,
                    speedup,
                    result.imagePath()));
        }

        return report.toString();
    }

    private void writeReport(Path output, String report) {
        try {
            Path parent = output.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(output, report);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось сохранить отчёт benchmark: " + output, exception);
        }
    }
}
