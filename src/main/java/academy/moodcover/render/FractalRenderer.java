package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.random.RandomGenerator;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Рендерер фрактальных изображений на основе алгоритма Chaos Game.
 *
 * <p>Генерация состоит из трёх этапов: определения границ фрактала, накопления попаданий и цветовых компонентов в
 * гистограмме, преобразования гистограммы в итоговое изображение.
 *
 * <p>При многопоточном рендеринге каждый поток использует собственный генератор случайных чисел и собственную
 * гистограмму. Перед тональной коррекцией гистограммы объединяются.
 */
public final class FractalRenderer {

    private static final Logger LOG = LoggerFactory.getLogger(FractalRenderer.class);

    private static final int PROGRESS_PARTS = 10;
    private static final int INTERRUPT_CHECK_INTERVAL = 1024;

    static final int WARMUP_ITERATIONS = 20;
    private static final int MAX_PREPASS_ITERATIONS = 100_000;

    private static final double HALF = 0.5;
    private static final double LOWER_PERCENTILE = 0.01;
    private static final double UPPER_PERCENTILE = 0.99;
    private static final double PADDING_FRACTION = 0.05;
    private static final double MINIMUM_SPAN = 1e-6;

    private static final int COLOR_MIN = 1;
    private static final int COLOR_MAX = 255;
    private static final int COLOR_RANGE = COLOR_MAX - COLOR_MIN;

    /**
     * Генерирует фрактальное изображение с использованием заданной конфигурации
     *
     * <p>Генератор случайных чисел инициализируется значением seed, что обеспечивает воспроизводимость результата при
     * одинаковых параметрах
     *
     * @param config конфигурация рендеринга
     * @return сгенерированное изображение
     * @throws IllegalArgumentException если конфигурация равна null
     */
    public BufferedImage render(RenderConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("Конфигурация не должна быть null");
        }

        return render(config, new SplittableRandom(config.seed()));
    }

    /**
     * Выполняет основной цикл генерации фрактала
     *
     * <p>На каждой итерации к текущей точке применяется случайно выбранное аффинное преобразование, после чего
     * результаты вариаций смешиваются с учётом их весов
     *
     * <p>Цвет точки определяется индексом выбранного аффинного преобразования и предыдущим цветовым индексом. После
     * прогревочных итераций координаты переводятся в пиксели, а попадания накапливаются в гистограмме
     *
     * <p>Предварительный и основной проходы используют отдельные генераторы случайных чисел, чтобы предварительный
     * проход не изменял последовательность случайных чисел основного прохода
     *
     * @param config конфигурация рендеринга
     * @param random генератор случайных чисел
     * @return сгенерированное изображение
     * @throws IllegalArgumentException если конфигурация или генератор равны null
     */
    public BufferedImage render(RenderConfig config, RandomGenerator.SplittableGenerator random) {

        if (config == null) {
            throw new IllegalArgumentException("Конфигурация не должна быть null");
        }

        if (random == null) {
            throw new IllegalArgumentException("Генератор случайных чисел не должен быть null");
        }

        int width = config.width();
        int height = config.height();

        RandomGenerator.SplittableGenerator prepassRandom = random.split();
        RandomGenerator.SplittableGenerator renderRandom = random.split();

        LOG.info("Определение границ области изображения");
        Viewport viewport = createViewport(config, prepassRandom);

        LOG.info("Границы области определены; накопление {} точек", config.iterations());

        Histogram histogram;

        if (config.threads() == 1) {
            histogram = accumulate(config, viewport, renderRandom, config.iterations(), true);
        } else {
            histogram = accumulateParallel(config, viewport, renderRandom);
        }

        LOG.info(
                "Выполнено {} из {} итераций; выполняется тональная коррекция",
                config.iterations(),
                config.iterations());

        return createImage(width, height, histogram, config.gamma());
    }

    private Histogram accumulate(
            RenderConfig config,
            Viewport viewport,
            RandomGenerator.SplittableGenerator random,
            long iterations,
            boolean logProgress) {

        int pixelCount = Math.multiplyExact(config.width(), config.height());
        Histogram histogram = new Histogram(pixelCount);

        Point point = new Point(HALF, HALF);
        double colorIndex = COLOR_MIN;

        List<AffineTransform> affines = config.affines();
        List<WeightedVariation> variations = config.variations();

        int affineCount = affines.size();
        ColorPalette palette = new ColorPalette(config.palette());

        RotationalSymmetry symmetry = new RotationalSymmetry(config.width(), config.height(), config.symmetryLevel());

        long totalIterations = Math.addExact(iterations, WARMUP_ITERATIONS);
        long progressInterval = (iterations - 1) / PROGRESS_PARTS + 1;

        for (long iteration = 0; iteration < totalIterations; iteration++) {

            if ((iteration % INTERRUPT_CHECK_INTERVAL) == 0
                    && Thread.currentThread().isInterrupted()) {
                throw new CancellationException("Работа потока была отменена");
            }

            long completedIterations = iteration - WARMUP_ITERATIONS;

            if (logProgress && completedIterations > 0 && completedIterations % progressInterval == 0) {
                LOG.info("Выполнено {} из {} итераций", completedIterations, iterations);
            }

            int affineIndex = random.nextInt(affineCount);

            point = affines.get(affineIndex).apply(point);
            point = VariationMixer.apply(point, variations);

            if (!Double.isFinite(point.x()) || !Double.isFinite(point.y())) {
                point = new Point(HALF, HALF);
                colorIndex = COLOR_MIN;
                continue;
            }

            double colorPosition = (double) affineIndex / Math.max(1, affineCount - 1);

            double targetColor = COLOR_MIN + colorPosition * COLOR_RANGE;
            colorIndex = (colorIndex + targetColor) / 2.0;

            if (iteration < WARMUP_ITERATIONS) {
                continue;
            }

            int pixelX = viewport.toPixelX(point.x());
            int pixelY = viewport.toPixelY(point.y());

            if (!viewport.contains(pixelX, pixelY)) {
                continue;
            }
            int color = palette.getColor((int) Math.round(colorIndex));

            if (config.symmetryLevel() == RenderConfig.DEFAULT_SYMMETRY_LEVEL) {
                histogram.add(viewport.toPixelIndex(pixelX, pixelY), color);
            } else {
                symmetry.add(histogram, pixelX, pixelY, color);
            }
        }

        return histogram;
    }

    private Histogram accumulateParallel(
            RenderConfig config, Viewport viewport, RandomGenerator.SplittableGenerator random) {

        int threadCount = (int) Math.min(config.threads(), config.iterations());

        LOG.info("Запуск параллельного рендеринга: {} потоков", threadCount);

        List<Future<Histogram>> futures = new ArrayList<>(threadCount);

        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            ExecutorCompletionService<Histogram> completionService = new ExecutorCompletionService<>(executor);
            try {
                for (int workerIndex = 0; workerIndex < threadCount; workerIndex++) {
                    long workerIterations = iterationsForWorker(config.iterations(), threadCount, workerIndex);
                    RandomGenerator.SplittableGenerator workerRandom = random.split();

                    futures.add(completionService.submit(
                            () -> accumulate(config, viewport, workerRandom, workerIterations, false)));
                }

                List<Histogram> histograms = new ArrayList<>(threadCount);

                for (int i = 0; i < threadCount; i++) {
                    completionService.take().get();
                }

                for (Future<Histogram> future : futures) {
                    histograms.add(future.get());
                }
                Histogram result = histograms.getFirst();

                for (int i = 1; i < histograms.size(); i++) {
                    result.merge(histograms.get(i));
                }

                LOG.info("Результаты потоков объединены");

                return result;

            } catch (InterruptedException exception) {
                cancelTasks(futures);
                Thread.currentThread().interrupt();

                throw new IllegalStateException("Параллельный рендеринг был прерван", exception);

            } catch (ExecutionException exception) {
                cancelTasks(futures);

                Throwable cause = exception.getCause();

                if (cause == null) {
                    throw new IllegalStateException("Ошибка при выполнении параллельного рендеринга", exception);
                }

                String message = cause.getMessage();
                String details = cause.getClass().getSimpleName();

                if (message != null && !message.isBlank()) {
                    details += ": " + message;
                }

                throw new IllegalStateException("Ошибка при выполнении параллельного рендеринга: " + details, cause);
            } catch (RejectedExecutionException | CancellationException exception) {
                cancelTasks(futures);
                throw new IllegalStateException("Не удалось выполнить задачи параллельного рендеринга", exception);
            }
        }
    }

    private void cancelTasks(List<Future<Histogram>> futures) {
        for (Future<Histogram> future : futures) {
            future.cancel(true);
        }
    }

    static long iterationsForWorker(long iterations, int threadCount, int workerIndex) {
        long baseIterations = iterations / threadCount;
        long remainder = iterations % threadCount;

        return baseIterations + (workerIndex < remainder ? 1 : 0);
    }

    /**
     * Формирует область отображения фрактала на основе найденных границ
     *
     * <p>К границам добавляются отступы, чтобы фрактал не прилегал вплотную к краям изображения. Затем область
     * расширяется с учётом соотношения сторон изображения для сохранения пропорций фрактала.
     *
     * <p>Минимальный размер области ограничен положительным значением, чтобы избежать вырожденных границ
     *
     * @param config конфигурация рендеринга
     * @param random генератор случайных чисел для предварительного прохода
     * @return область отображения фрактала
     */
    private Viewport createViewport(RenderConfig config, RandomGenerator.SplittableGenerator random) {

        Bounds bounds = findBounds(config, random);

        double minX = bounds.minX();
        double maxX = bounds.maxX();
        double minY = bounds.minY();
        double maxY = bounds.maxY();

        double centerX = (minX + maxX) / 2.0;
        double centerY = (minY + maxY) / 2.0;

        double spanX = Math.max(maxX - minX, MINIMUM_SPAN);
        double spanY = Math.max(maxY - minY, MINIMUM_SPAN);

        spanX *= 1.0 + 2.0 * PADDING_FRACTION;
        spanY *= 1.0 + 2.0 * PADDING_FRACTION;

        double aspectRatio = (double) config.width() / config.height();

        if (spanX / spanY < aspectRatio) {
            spanX = spanY * aspectRatio;
        } else {
            spanY = spanX / aspectRatio;
        }

        minX = centerX - spanX / 2.0;
        maxX = centerX + spanX / 2.0;
        minY = centerY - spanY / 2.0;
        maxY = centerY + spanY / 2.0;

        return new Viewport(config.width(), config.height(), minX, maxX, minY, maxY);
    }
    /**
     * Определяет границы фрактала с помощью предварительного прохода алгоритма Chaos Game
     *
     * <p>Первые итерации отбрасываются, чтоб уменьшить влияние начального положения точки. Для определения границ
     * используются 1-й и 99-й процентили координат. Это позволяет уменьшить влияние выбросов на масштаб итогового
     * изображения
     *
     * @param config конфигурация рендеринга
     * @param random генератор случайных чисел для предварительного прохода
     * @return границы области, содержащей основную часть фрактала
     */
    private Bounds findBounds(RenderConfig config, RandomGenerator.SplittableGenerator random) {

        int sampleCount = (int) Math.min(config.iterations(), MAX_PREPASS_ITERATIONS);

        double[] xCoordinates = new double[sampleCount];
        double[] yCoordinates = new double[sampleCount];

        Point point = new Point(HALF, HALF);

        List<AffineTransform> affines = config.affines();
        List<WeightedVariation> variations = config.variations();

        int affineCount = affines.size();
        int validSamples = 0;

        long totalIterations = (long) sampleCount + WARMUP_ITERATIONS;

        for (long iteration = 0; iteration < totalIterations; iteration++) {
            int affineIndex = random.nextInt(affineCount);

            point = affines.get(affineIndex).apply(point);
            point = VariationMixer.apply(point, variations);

            if (!Double.isFinite(point.x()) || !Double.isFinite(point.y())) {
                point = new Point(HALF, HALF);
                continue;
            }

            if (iteration < WARMUP_ITERATIONS) {
                continue;
            }

            xCoordinates[validSamples] = point.x();
            yCoordinates[validSamples] = point.y();
            validSamples++;
        }

        if (validSamples == 0) {
            return new Bounds(0, 1, 0, 1);
        }

        xCoordinates = Arrays.copyOf(xCoordinates, validSamples);
        yCoordinates = Arrays.copyOf(yCoordinates, validSamples);

        Arrays.sort(xCoordinates);
        Arrays.sort(yCoordinates);

        int lowerIndex = (int) Math.floor((validSamples - 1) * LOWER_PERCENTILE);

        int upperIndex = (int) Math.ceil((validSamples - 1) * UPPER_PERCENTILE);

        return new Bounds(
                xCoordinates[lowerIndex], xCoordinates[upperIndex], yCoordinates[lowerIndex], yCoordinates[upperIndex]);
    }

    /**
     * Преобразует накопленную гистограмму в итоговое rgb-изображение
     *
     * <p>Цвет каждого пикселя определяется усреднением накопленных цветовых компонентов. Яркость рассчитывается с
     * использованием логарифмической нормализации плотности попаданий, чтобы области с меньшей плотностью оставались
     * различимыми
     *
     * @param width ширина изображения
     * @param height высота изображения
     * @param histogram накопленная гистограмма попаданий
     * @return итоговое изображение
     */
    BufferedImage createImage(int width, int height, Histogram histogram) {
        return createImage(width, height, histogram, RenderConfig.DEFAULT_GAMMA);
    }

    BufferedImage createImage(int width, int height, Histogram histogram, double gamma) {

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        long maxHits = histogram.getMaxHits();

        if (maxHits == 0) {
            return image;
        }

        double logMaxHits = Math.log1p((double) maxHits);

        for (int i = 0; i < histogram.size(); i++) {
            long hits = histogram.getHits(i);

            if (hits == 0) {
                continue;
            }

            double brightness = Math.log1p((double) hits) / logMaxHits;
            brightness = applyGamma(brightness, gamma);

            int red = (int) Math.round(histogram.getRed(i) / (double) hits * brightness);

            int green = (int) Math.round(histogram.getGreen(i) / (double) hits * brightness);

            int blue = (int) Math.round(histogram.getBlue(i) / (double) hits * brightness);

            int color = Rgb.pack(red, green, blue);

            image.setRGB(i % width, i / width, color);
        }

        return image;
    }

    public void save(BufferedImage image, Path output) {
        if (image == null) {
            throw new IllegalArgumentException("Изображение не должно быть null");
        }

        if (output == null) {
            throw new IllegalArgumentException("Путь к файлу не должен быть null");
        }

        try {
            Path parent = output.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (!ImageIO.write(image, "PNG", output.toFile())) {
                throw new IllegalStateException("Не удалось сохранить изображение в формате PNG");
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Ошибка при сохранении изображения: " + output, exception);
        }
    }
    /** Применяет гамма-коррекцию к нормализованной яркости. */
    static double applyGamma(double brightness, double gamma) {
        if (gamma == RenderConfig.DEFAULT_GAMMA || brightness == 0.0 || brightness == 1.0) {
            return brightness;
        }

        return Math.pow(brightness, 1.0 / gamma);
    }

    private record Bounds(double minX, double maxX, double minY, double maxY) {}
}
