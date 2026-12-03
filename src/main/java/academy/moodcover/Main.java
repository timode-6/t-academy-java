package academy.moodcover;

import academy.moodcover.config.CliOptions;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.render.FractalRenderer;
import academy.moodcover.render.RenderConfig;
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
        CliOptions options = new CliOptions();
        CommandLine cli = new CommandLine(options);
        try {
            CommandLine.ParseResult parsed = cli.parseArgs(args);
            if (CommandLine.printHelpIfRequested(parsed)) {
                return SUCCESS_EXIT_CODE;
            }
            RenderConfig config = ConfigResolver.resolve(options);
            LOG.info(
                    "Рендеринг {}x{}, итераций: {}, seed: {}, запрошено потоков: {}",
                    config.width(),
                    config.height(),
                    config.iterations(),
                    config.seed(),
                    config.threads());
            if (config.threads() > 1) {
                LOG.info("Поддерживается только однопоточный рендеринг; запрошенное число потоков не используется.");
            }
            FractalRenderer renderer = new FractalRenderer();
            LOG.info("Генерация изображения (выбор области, гистограмма и тональная коррекция)");
            var image = renderer.render(config);
            LOG.info("Сохранение PNG: {}", config.output());
            renderer.save(image, config.output());
            System.out.println("Изображение успешно сохранено: " + config.output());
            return SUCCESS_EXIT_CODE;
        } catch (CommandLine.ParameterException | IllegalStateException | IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
            LOG.debug("Ошибка рендеринга или конфигурации", exception);
            return ERROR_EXIT_CODE;
        }
    }
}
