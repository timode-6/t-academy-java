package academy.dealradar;

import academy.dealradar.cli.CliOptions;
import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ConfigReader;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.config.ProviderConfig;
import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import academy.dealradar.provider.ProviderAClient;
import academy.dealradar.service.OfferSelector;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

/** Точка входа в Deal Radar. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final int SUCCESS_EXIT_CODE = 0;
    private static final int ERROR_EXIT_CODE = 1;
    private static final int USAGE_EXIT_CODE = 2;

    private static final long MINOR_UNITS_PER_MAJOR_UNIT = 100L;
    private static final String PROVIDER_A_ID = "provider-a";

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
        ProviderConfig provider;

        try {
            config = ConfigReader.read(options.configPath());

            product = config.products().stream()
                    .filter(item -> item.id().equals(options.productId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Неизвестный товар: " + options.productId()));

            provider = config.providers().stream()
                    .filter(item -> item.id().equals(PROVIDER_A_ID))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("В конфигурации отсутствует " + PROVIDER_A_ID));

        } catch (IllegalArgumentException exception) {
            LOG.error("Ошибка конфигурации: {}", exception.getMessage());
            return USAGE_EXIT_CODE;
        }

        try {
            ProviderAClient client = new ProviderAClient();

            var offers = client.fetchOptional(provider, product.id()).stream().toList();

            var bestOffer = new OfferSelector().selectBest(offers);

            System.out.println(provider.id() + " -> OK");

            if (bestOffer.isEmpty()) {
                System.out.println("Предложений нет");
                return SUCCESS_EXIT_CODE;
            }

            Offer offer = bestOffer.orElseThrow();

            System.out.println("Лучшее предложение: " + offer.title());
            System.out.println("Цена: " + formatMoney(offer.price()));
            System.out.println("Срок доставки (дни): " + offer.deliveryDays());

            return SUCCESS_EXIT_CODE;

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOG.error("Запрос прерван", exception);
            return ERROR_EXIT_CODE;

        } catch (IOException | IllegalArgumentException exception) {
            LOG.error("Ошибка при запросе к провайдеру: {}", exception.getMessage());
            return ERROR_EXIT_CODE;
        }
    }

    private static String formatMoney(Money money) {
        long majorUnits = money.amountMinor() / MINOR_UNITS_PER_MAJOR_UNIT;
        long minorUnits = money.amountMinor() % MINOR_UNITS_PER_MAJOR_UNIT;

        return "%d.%02d %s".formatted(majorUnits, minorUnits, money.currency());
    }
}
