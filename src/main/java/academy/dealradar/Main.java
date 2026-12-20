package academy.dealradar;

import academy.dealradar.cli.CliOptions;
import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ConfigReader;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.domain.Alert;
import academy.dealradar.domain.CheckStatus;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import academy.dealradar.history.PriceHistory;
import academy.dealradar.notification.FileNotifier;
import academy.dealradar.report.ProductReport;
import academy.dealradar.report.ReportWriter;
import academy.dealradar.report.RunReport;
import academy.dealradar.service.AlertEvaluator;
import academy.dealradar.service.DealRadarService;
import academy.dealradar.service.PriceChecker;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
            paths = validatePaths(options);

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

            printReport(report);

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

    private record ValidatedPaths(Path config, Path history, Optional<Path> report, Optional<Path> notifyFile) {}

    private static ValidatedPaths validatePaths(CliOptions options) {

        try {
            Path config = options.configPath().toRealPath();

            if (!Files.isRegularFile(config)) {
                throw new IllegalArgumentException("Файл конфигурации не является обычным файлом: " + config);
            }

            Path history = resolveOutputPath(options.historyPath());

            Optional<Path> report = options.reportPath().map(Main::resolveOutputPath);

            Optional<Path> notifyFile = options.notifyFile().map(Main::resolveOutputPath);

            List<Path> paths = new ArrayList<>();

            paths.add(config);
            paths.add(history);
            report.ifPresent(paths::add);
            notifyFile.ifPresent(paths::add);

            validateNoCollisions(paths);

            return new ValidatedPaths(config, history, report, notifyFile);

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Не удалось проверить пути файлов: " + exception.getMessage(), exception);
        }
    }

    private static Path resolveOutputPath(Path requestedPath) {

        Path absolutePath = requestedPath.toAbsolutePath();

        Path fileName = absolutePath.getFileName();
        Path parent = absolutePath.getParent();

        if (fileName == null
                || parent == null
                || fileName.toString().equals(".")
                || fileName.toString().equals("..")) {

            throw new IllegalArgumentException("Некорректный путь выходного файла: " + requestedPath);
        }

        try {
            Files.createDirectories(parent);

            Path realParent = parent.toRealPath();

            Path candidate = realParent.resolve(fileName);

            if (Files.exists(candidate, LinkOption.NOFOLLOW_LINKS)) {
                candidate = candidate.toRealPath();
            }

            if (Files.exists(candidate) && !Files.isRegularFile(candidate)) {
                throw new IllegalArgumentException("Выходной путь не является обычным файлом: " + candidate);
            }

            return candidate;

        } catch (IOException exception) {
            throw new IllegalArgumentException("Не удалось разрешить выходной путь: " + requestedPath, exception);
        }
    }

    private static void validateNoCollisions(List<Path> paths) {

        for (int i = 0; i < paths.size(); i++) {

            for (int j = i + 1; j < paths.size(); j++) {

                Path first = paths.get(i);
                Path second = paths.get(j);

                try {
                    boolean samePath = first.equals(second);

                    boolean sameFile = Files.exists(first) && Files.exists(second) && Files.isSameFile(first, second);

                    if (samePath || sameFile) {
                        throw new IllegalArgumentException(
                                "Несколько параметров указывают на один файл: " + first + " и " + second);
                    }

                } catch (IOException exception) {
                    throw new IllegalArgumentException(
                            "Не удалось проверить совпадение путей: " + first + " и " + second, exception);
                }
            }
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

    private static void printReport(RunReport report) {

        System.out.println();
        System.out.println("==================================");
        System.out.println("       DEAL RADAR REPORT");
        System.out.println("==================================");

        System.out.println("Время запуска: " + report.generatedAt());

        for (ProductReport product : report.products()) {

            System.out.println();
            System.out.println("----------------------------------");
            System.out.println("Товар: " + product.productId());
            System.out.println("Статус: " + product.status());

            for (Offer offer : product.offers()) {
                System.out.println();
                System.out.println("Провайдер: " + offer.providerId());
                System.out.println("Название: " + offer.title());
                System.out.println("Цена: " + offer.price().format());
                System.out.println("Доступность: " + (offer.available() ? "Да" : "Нет"));
                System.out.println("Доставка: " + offer.deliveryDays() + " дн.");
                System.out.println("URL: " + offer.url());
            }

            for (ProviderError error : product.providerErrors()) {
                System.out.println();
                System.out.println(error.providerId() + " -> ERROR: " + error.reason());

                if (error.statusCode() != null) {
                    System.out.println("HTTP status: " + error.statusCode());
                }
            }

            if (product.bestOffer() != null) {
                System.out.println();
                System.out.println("Лучшее предложение: " + product.bestOffer().providerId());
                System.out.println("Лучшая цена: " + product.bestOffer().price().format());
            } else {
                System.out.println("Лучшее доступное предложение отсутствует.");
            }

            for (Alert alert : product.alerts()) {
                System.out.println();
                System.out.println("ALERT: " + alert.type().code());
                System.out.println("Цена: " + alert.price().format());
            }
        }

        System.out.println();
        System.out.println("==================================");
    }

    private static int determineExitCode(RunReport report) {

        boolean allFailed = report.products().stream().allMatch(product -> product.status() == CheckStatus.FAILED);

        return allFailed ? ERROR_EXIT_CODE : SUCCESS_EXIT_CODE;
    }
}
