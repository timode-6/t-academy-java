package academy.dealradar;

import academy.dealradar.cli.CliOptions;
import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ConfigReader;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.service.PriceChecker;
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
        CommandLine commandLine = new CommandLine(options);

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
        ProductConfig product;

        try {
            config = ConfigReader.read(options.configPath());

            product = config.products().stream()
                    .filter(item -> item.id().equals(options.productId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Неизвестный товар: " + options.productId()));

        } catch (IllegalArgumentException exception) {
            LOG.error("Ошибка конфигурации: {}", exception.getMessage());
            return USAGE_EXIT_CODE;
        }

        try {
            var result = new PriceChecker().check(config, product);

            for (String providerId : result.successfulProviderIds()) {
                System.out.println(providerId + " -> OK");
            }

            for (var error : result.providerErrors()) {
                System.out.println(error.providerId() + " -> ERROR: " + error.reason());
            }

            if (result.successfulProviderIds().isEmpty()) {
                System.out.println("Ни один провайдер не ответил успешно");
                return ERROR_EXIT_CODE;
            }

            if (result.bestOffer().isEmpty()) {
                System.out.println("Предложений нет");
                return SUCCESS_EXIT_CODE;
            }

            var offer = result.bestOffer().orElseThrow();

            System.out.println("Лучшее предложение: " + offer.providerId());
            System.out.println("Товар: " + offer.title());
            System.out.println("Цена: " + offer.price().format());
            System.out.println("Срок доставки (дни): " + offer.deliveryDays());

            return SUCCESS_EXIT_CODE;

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOG.error("Запрос прерван", exception);
            return ERROR_EXIT_CODE;
        }
    }
}
