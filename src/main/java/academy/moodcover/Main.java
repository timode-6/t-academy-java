package academy.moodcover;

import academy.moodcover.benchmark.BenchmarkRunner;
import academy.moodcover.config.BenchmarkOptions;
import academy.moodcover.config.CliOptions;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.render.FractalRenderer;
import academy.moodcover.render.RenderConfig;
import java.nio.file.Path;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    private static final int SUCCESS_EXIT_CODE = 0;
    private static final int ERROR_EXIT_CODE = 1;

    private Main() {}

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != SUCCESS_EXIT_CODE) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args) {
        if (args.length > 0 && "benchmark".equals(args[0])) {
            return runBenchmark(Arrays.copyOfRange(args, 1, args.length));
        }
        CliOptions options = new CliOptions();
        CommandLine cli = new CommandLine(options);
        try {
            CommandLine.ParseResult parsed = cli.parseArgs(args);
            if (CommandLine.printHelpIfRequested(parsed)) {
                return SUCCESS_EXIT_CODE;
            }
            int batch = options.batch();
            RenderConfig config = ConfigResolver.resolve(options);

            renderBatch(config, batch);

            return SUCCESS_EXIT_CODE;
        } catch (CommandLine.ParameterException | IllegalStateException | IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
            LOG.debug("Ошибка рендеринга или конфигурации", exception);
            return ERROR_EXIT_CODE;
        }
    }

    private static void renderBatch(RenderConfig config, int batch) {
        try {
            Math.addExact(config.seed(), batch - 1L);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Диапазон seed для пакетной генерации слишком велик", exception);
        }

        FractalRenderer renderer = new FractalRenderer();

        if (batch == 1) {
            renderImage(renderer, config);
            return;
        }

        for (int i = 0; i < batch; i++) {
            LOG.info("Генерация изображения {} из {}", i + 1, batch);

            RenderConfig imageConfig = config.withSeedAndOutput(config.seed() + i, batchOutput(config.output(), i + 1));

            renderImage(renderer, imageConfig);
        }
    }

    private static void renderImage(FractalRenderer renderer, RenderConfig config) {

        LOG.info(
                "Рендеринг {}x{}, итераций: {}, seed: {}, запрошено потоков: {}",
                config.width(),
                config.height(),
                config.iterations(),
                config.seed(),
                config.threads());

        LOG.info("Генерация изображения (выбор области, гистограмма и тональная коррекция)");

        var image = renderer.render(config);

        LOG.info("Сохранение PNG: {}", config.output());
        renderer.save(image, config.output());

        System.out.println("Изображение успешно сохранено: " + config.output());
    }

    private static Path batchOutput(Path output, int number) {
        String filename = output.getFileName().toString();
        int extensionIndex = filename.lastIndexOf('.');

        String name = filename.substring(0, extensionIndex);
        String extension = filename.substring(extensionIndex);

        return output.resolveSibling(name + "-" + number + extension);
    }

    private static int runBenchmark(String[] args) {
        BenchmarkOptions options = new BenchmarkOptions();
        CommandLine cli = new CommandLine(options);

        try {
            CommandLine.ParseResult parsed = cli.parseArgs(args);

            if (CommandLine.printHelpIfRequested(parsed)) {
                return SUCCESS_EXIT_CODE;
            }

            var threadCounts = options.threadCounts();
            RenderConfig config = ConfigResolver.resolve(options);

            BenchmarkRunner runner = new BenchmarkRunner();
            runner.run(config, threadCounts, options.output());

            System.out.println("Отчёт benchmark успешно сохранён: " + options.output());

            return SUCCESS_EXIT_CODE;
        } catch (CommandLine.ParameterException | IllegalStateException | IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
            LOG.debug("Ошибка выполнения benchmark", exception);

            return ERROR_EXIT_CODE;
        }
    }
}
