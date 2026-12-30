package academy.dealradar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.dealradar.domain.Money;
import academy.dealradar.history.PriceHistory;
import academy.dealradar.history.PriceHistoryEntry;
import academy.dealradar.mock.MockPartnerServer;
import academy.dealradar.support.CliRunner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DealRadarCliTest {

    private static final String PRODUCT_HEADPHONES = "headphones-x";
    private static final String PRODUCT_LAPTOP = "laptop-pro";
    private static final String PRODUCT_COFFEE = "coffee-machine";

    private static final String PROVIDER_A = "provider-a";
    private static final String PROVIDER_B = "provider-b";
    private static final String PROVIDER_C = "provider-c";

    private static final String TARGET_ALERT = "target_price_reached";
    private static final String DROP_ALERT = "price_drop";

    private static final String CURRENCY = "RUB";

    private static final long TARGET_PRICE = 739_000L;
    private static final long FIRST_PRICE = 749_000L;

    private static final int TIMEOUT_MS = 2_000;
    private static final int RETRY_COUNT = 0;
    private static final int HTTP_SERVER_ERROR = 500;
    private static final int STOP_DELAY_SECONDS = 0;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @TempDir
    private Path tempDir;

    @Test
    @DisplayName("Возвращение провайдеров не вызывает ложный price_drop")
    void recoveryDoesNotTriggerPriceDrop() throws IOException {

        var server = MockPartnerServer.start(0);

        try {
            int port = server.getAddress().getPort();

            Path historyFile = tempDir.resolve("history.json");

            Path firstConfig = writeConfig(tempDir.resolve("first-config.json"), port, Set.of(PROVIDER_B, PROVIDER_C));

            Path secondConfig = writeConfig(tempDir.resolve("second-config.json"), port, Set.of());

            CliRunner.Result firstRun = CliRunner.run(
                    tempDir,
                    null,
                    "--config",
                    firstConfig.toString(),
                    "--product",
                    PRODUCT_HEADPHONES,
                    "--history",
                    historyFile.toString());

            assertEquals(0, firstRun.exitCode(), firstRun.toString());
            assertTrue(Files.exists(historyFile));

            assertEquals(List.of(FIRST_PRICE), pricesForProduct(historyFile, PRODUCT_HEADPHONES));
            assertTrue(objectMapper
                    .readTree(historyFile.toFile())
                    .get(0)
                    .get("degraded")
                    .asBoolean());
            Path reportFile = tempDir.resolve("report.json");

            CliRunner.Result secondRun = CliRunner.run(
                    tempDir,
                    null,
                    "--config",
                    secondConfig.toString(),
                    "--all",
                    "--history",
                    historyFile.toString(),
                    "--report",
                    reportFile.toString(),
                    "--format",
                    "json");

            assertEquals(0, secondRun.exitCode(), secondRun.toString());
            assertTrue(Files.exists(reportFile));

            JsonNode report = objectMapper.readTree(reportFile.toFile());
            JsonNode products = report.get("products");

            assertEquals(3, products.size());

            JsonNode headphones = findProduct(products, PRODUCT_HEADPHONES).orElseThrow();

            assertEquals(
                    PROVIDER_C, headphones.get("bestOffer").get("providerId").asText());

            assertEquals(
                    TARGET_PRICE,
                    headphones.get("bestOffer").get("price").get("amountMinor").asLong());

            assertEquals(Set.of(TARGET_ALERT), alertTypes(headphones));

            assertEquals(List.of(FIRST_PRICE, TARGET_PRICE), pricesForProduct(historyFile, PRODUCT_HEADPHONES));

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    @Test
    @DisplayName("Если все провайдеры завершились ошибкой, CLI возвращает 1")
    void allProvidersFailedReturnsError() throws IOException {

        var server = MockPartnerServer.start(0);

        try {
            int port = server.getAddress().getPort();

            Path configFile = writeConfig(
                    tempDir.resolve("failed-config.json"), port, Set.of(PROVIDER_A, PROVIDER_B, PROVIDER_C));

            Path historyFile = tempDir.resolve("failed-history.json");
            Path reportFile = tempDir.resolve("failed-report.json");

            CliRunner.Result result = CliRunner.run(
                    tempDir,
                    null,
                    "--config",
                    configFile.toString(),
                    "--product",
                    PRODUCT_HEADPHONES,
                    "--history",
                    historyFile.toString(),
                    "--report",
                    reportFile.toString(),
                    "--format",
                    "json");

            assertEquals(1, result.exitCode(), result.toString());

            assertTrue(Files.exists(reportFile));

            JsonNode report = objectMapper.readTree(reportFile.toFile());

            JsonNode product =
                    findProduct(report.get("products"), PRODUCT_HEADPHONES).orElseThrow();

            assertEquals("FAILED", product.get("status").asText());

            assertEquals(3, product.get("providerErrors").size());

            for (JsonNode error : product.get("providerErrors")) {
                assertEquals(HTTP_SERVER_ERROR, error.get("statusCode").asInt());
            }

            assertTrue(product.get("offers").isEmpty());
            assertTrue(product.get("alerts").isEmpty());

            assertTrue(product.get("bestOffer").isNull());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    @Test
    @DisplayName("Снижение цены после полной проверки вызывает оба уведомления")
    void lowerPriceAfterCompleteCheckTriggersBothAlerts() throws IOException {

        var server = MockPartnerServer.start(0);

        try {
            int port = server.getAddress().getPort();

            Path config = writeConfig(tempDir.resolve("config.json"), port, Set.of());

            Path historyFile = tempDir.resolve("history.json");
            Path reportFile = tempDir.resolve("report.json");

            var history = new PriceHistory(historyFile);

            history.add(
                    new PriceHistoryEntry(PRODUCT_HEADPHONES, new Money(FIRST_PRICE, CURRENCY), Instant.EPOCH, false));

            history.save();

            var run = CliRunner.run(
                    tempDir,
                    null,
                    "--config",
                    config.toString(),
                    "--product",
                    PRODUCT_HEADPHONES,
                    "--history",
                    historyFile.toString(),
                    "--report",
                    reportFile.toString());

            assertEquals(0, run.exitCode(), run.toString());

            JsonNode products = objectMapper.readTree(reportFile.toFile()).get("products");

            JsonNode headphones = findProduct(products, PRODUCT_HEADPHONES).orElseThrow();

            assertEquals(Set.of(TARGET_ALERT, DROP_ALERT), alertTypes(headphones));

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    private List<Long> pricesForProduct(Path historyFile, String productId) throws IOException {

        JsonNode history = objectMapper.readTree(historyFile.toFile());

        List<Long> prices = new ArrayList<>();

        for (JsonNode entry : history) {
            if (productId.equals(entry.get("productId").asText())) {
                prices.add(entry.get("bestPrice").get("amountMinor").asLong());
            }
        }

        return prices;
    }

    private static Optional<JsonNode> findProduct(JsonNode products, String productId) {

        for (JsonNode product : products) {
            if (productId.equals(product.get("productId").asText())) {
                return Optional.of(product);
            }
        }

        return Optional.empty();
    }

    private Path writeConfig(Path configFile, int port, Set<String> failingProviders) throws IOException {

        String baseUrl = "http://localhost:" + port;

        String providerAUrl = providerUrl(baseUrl, PROVIDER_A, failingProviders);
        String providerBUrl = providerUrl(baseUrl, PROVIDER_B, failingProviders);
        String providerCUrl = providerUrl(baseUrl, PROVIDER_C, failingProviders);

        String config = """
                {
                  "timeoutMs": %d,
                  "retryCount": %d,
                  "currency": "%s",
                  "providers": [
                    {
                      "id": "%s",
                      "url": "%s"
                    },
                    {
                      "id": "%s",
                      "url": "%s"
                    },
                    {
                      "id": "%s",
                      "url": "%s"
                    }
                  ],
                  "products": [
                    {
                      "id": "%s",
                      "targetPriceMinor": %d
                    },
                    {
                      "id": "%s",
                      "targetPriceMinor": 0
                    },
                    {
                      "id": "%s",
                      "targetPriceMinor": 0
                    }
                  ]
                }
                """.formatted(
                        TIMEOUT_MS,
                        RETRY_COUNT,
                        CURRENCY,
                        PROVIDER_A,
                        providerAUrl,
                        PROVIDER_B,
                        providerBUrl,
                        PROVIDER_C,
                        providerCUrl,
                        PRODUCT_HEADPHONES,
                        TARGET_PRICE,
                        PRODUCT_LAPTOP,
                        PRODUCT_COFFEE);

        Files.writeString(configFile, config, StandardCharsets.UTF_8);

        return configFile;
    }

    private static String providerUrl(String baseUrl, String providerId, Set<String> failingProviders) {

        String url = baseUrl + "/" + providerId + "/offers";

        if (failingProviders.contains(providerId)) {
            return url + "?mode=" + HTTP_SERVER_ERROR;
        }

        return url;
    }

    private static Set<String> alertTypes(JsonNode product) {
        Set<String> types = new HashSet<>();

        for (JsonNode alert : product.get("alerts")) {
            types.add(alert.get("type").asText());
        }

        return types;
    }
}
