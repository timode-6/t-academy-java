package academy.dealradar;

import academy.dealradar.cli.CliOptions;
import academy.dealradar.cli.ConsoleReportPrinter;
import academy.dealradar.cli.ValidatedPaths;
import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ConfigReader;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.domain.CheckStatus;
import academy.dealradar.history.PriceHistory;
import academy.dealradar.notification.FileNotifier;
import academy.dealradar.report.ReportWriter;
import academy.dealradar.report.RunReport;
import academy.dealradar.service.AlertEvaluator;
import academy.dealradar.service.DealRadarService;
import academy.dealradar.service.PriceChecker;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

/** Точка входа в Deal Radar. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final int SUCCESS_EXIT_CODE = 0;
    private static final int ERROR_EXIT_CODE = 1;
    private static final int USAGE_EXIT_CODE = 2;

    private Main() {}

    public static void main(String[] args) {
        int exitCode = run(args);

        if (exitCode != SUCCESS_EXIT_CODE) {
            System.exit(exitCode);
        }
    }

    private static int run(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        CliOptions options = new CliOptions();

        CommandLine commandLine = new CommandLine(options).setCaseInsensitiveEnumValuesAllowed(true);

        try {
            var parsed = commandLine.parseArgs(args);

            if (CommandLine.printHelpIfRequested(parsed)) {
                return SUCCESS_EXIT_CODE;
            }

        } catch (CommandLine.ParameterException exception) {
            LOG.error("Ошибка аргументов: {}", exception.getMessage());
            commandLine.usage(System.err);

            return USAGE_EXIT_CODE;
        }

        AppConfig config;
        List<ProductConfig> products;
        ValidatedPaths paths;

        try {
            paths = ValidatedPaths.from(options);

            config = ConfigReader.read(paths.config());
            products = selectProducts(config, options);

        } catch (IllegalArgumentException exception) {
            LOG.error("Ошибка конфигурации, путей или выбора товара: {}", exception.getMessage());

            return USAGE_EXIT_CODE;
        }

        try {
            PriceHistory history = new PriceHistory(paths.history());

            @Nullable
            FileNotifier notifier = paths.notifyFile().map(FileNotifier::new).orElse(null);

            DealRadarService service = new DealRadarService(
                    new PriceChecker(), new AlertEvaluator(), history, new ReportWriter(), notifier);

            RunReport report = service.run(config, products, paths.report(), options.format());

            ConsoleReportPrinter.print(report);

            return determineExitCode(report);

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            LOG.error("Выполнение проверки было прервано", exception);

            return ERROR_EXIT_CODE;

        } catch (IllegalStateException exception) {
            LOG.error("Ошибка выполнения приложения: {}", exception.getMessage(), exception);

            return ERROR_EXIT_CODE;
        }
    }

    private static List<ProductConfig> selectProducts(AppConfig config, CliOptions options) {

        if (options.all()) {
            return config.products();
        }

        String productId = options.productId();

        ProductConfig product = config.products().stream()
                .filter(item -> item.id().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Неизвестный товар: " + productId));

        return List.of(product);
    }

    private static int determineExitCode(RunReport report) {

        boolean allFailed = report.products().stream().allMatch(product -> product.status() == CheckStatus.FAILED);

        return allFailed ? ERROR_EXIT_CODE : SUCCESS_EXIT_CODE;
    }
}
