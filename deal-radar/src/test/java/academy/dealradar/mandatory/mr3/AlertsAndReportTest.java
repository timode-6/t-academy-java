package academy.dealradar.mandatory.mr3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.dealradar.config.ProductConfig;
import academy.dealradar.domain.Alert;
import academy.dealradar.domain.AlertType;
import academy.dealradar.domain.CheckResult;
import academy.dealradar.domain.CheckStatus;
import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import academy.dealradar.history.PriceHistory;
import academy.dealradar.history.PriceHistoryEntry;
import academy.dealradar.mock.MockPartnerServer;
import academy.dealradar.report.ProductReport;
import academy.dealradar.report.ReportFormat;
import academy.dealradar.report.ReportWriter;
import academy.dealradar.report.RunReport;
import academy.dealradar.service.AlertEvaluator;
import academy.dealradar.support.CliRunner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: алерты, история цен, отчёты и коды возврата. */
@DisplayName("MR3. Алерты, история, отчёты")
class AlertsAndReportTest {

    private static final String PRODUCT_ID = "headphones-x";
    private static final String CURRENCY = "RUB";

    private static final String PROVIDER_A_ID = "provider-a";
    private static final String PROVIDER_B_ID = "provider-b";
    private static final String PROVIDER_C_ID = "provider-c";

    private static final String PRODUCT_TITLE = "Наушники X";
    private static final String PRODUCT_URL = "https://partner.example/headphones-x";

    private static final long TARGET_PRICE = 700_000L;
    private static final long PRICE_BELOW_TARGET = 699_999L;
    private static final long PRICE_ABOVE_TARGET = 700_001L;

    private static final long PREVIOUS_PRICE = 749_000L;
    private static final long CURRENT_PRICE = 739_000L;
    private static final long HIGHER_PRICE = 750_000L;

    private static final int DELIVERY_DAYS = 2;
    private static final int HTTP_SERVER_ERROR = 500;

    private static final int STOP_DELAY_SECONDS = 0;
    private static final int TIMEOUT_MS = 2_000;
    private static final int NO_RETRIES = 0;

    private static final Instant FIRST_OBSERVATION = Instant.parse("2026-12-19T10:00:00Z");

    private static final Instant SECOND_OBSERVATION = Instant.parse("2026-12-19T11:00:00Z");

    private static final Instant THIRD_OBSERVATION = Instant.parse("2026-12-19T12:00:00Z");

    @TempDir
    private Path tempDir;

    @Test
    @DisplayName("Цена не выше целевой поднимает алерт target_price_reached")
    void targetPriceAlertIsRaised() {

        AlertEvaluator evaluator = new AlertEvaluator();

        ProductConfig product = new ProductConfig(PRODUCT_ID, TARGET_PRICE);

        Offer equalPriceOffer = offer(TARGET_PRICE);

        List<Alert> equalPriceAlerts = evaluator.evaluate(product, checkResult(equalPriceOffer), Optional.empty());

        assertEquals(1, equalPriceAlerts.size());
        assertEquals(AlertType.TARGET_PRICE_REACHED, equalPriceAlerts.getFirst().type());

        assertEquals(PRODUCT_ID, equalPriceAlerts.getFirst().productId());

        assertEquals(equalPriceOffer.price(), equalPriceAlerts.getFirst().price());

        Offer lowerPriceOffer = offer(PRICE_BELOW_TARGET);

        List<Alert> lowerPriceAlerts = evaluator.evaluate(product, checkResult(lowerPriceOffer), Optional.empty());

        assertEquals(1, lowerPriceAlerts.size());
        assertEquals(AlertType.TARGET_PRICE_REACHED, lowerPriceAlerts.getFirst().type());

        Offer higherPriceOffer = offer(PRICE_ABOVE_TARGET);

        List<Alert> higherPriceAlerts = evaluator.evaluate(product, checkResult(higherPriceOffer), Optional.empty());

        assertTrue(higherPriceAlerts.isEmpty());
    }

    @Test
    @DisplayName("Цена ниже предыдущей поднимает алерт price_drop")
    void priceDropAlertIsRaised() {

        AlertEvaluator evaluator = new AlertEvaluator();

        ProductConfig product = new ProductConfig(PRODUCT_ID, 0L);

        Offer lowerPriceOffer = offer(CURRENT_PRICE);

        List<Alert> lowerPriceAlerts = evaluator.evaluate(
                product, checkResult(lowerPriceOffer), Optional.of(new Money(PREVIOUS_PRICE, CURRENCY)));

        assertEquals(1, lowerPriceAlerts.size());
        assertEquals(AlertType.PRICE_DROP, lowerPriceAlerts.getFirst().type());

        assertEquals(CURRENT_PRICE, lowerPriceAlerts.getFirst().price().amountMinor());

        assertEquals(PROVIDER_A_ID, lowerPriceAlerts.getFirst().providerId());

        Offer equalPriceOffer = offer(PREVIOUS_PRICE);

        List<Alert> equalPriceAlerts = evaluator.evaluate(
                product, checkResult(equalPriceOffer), Optional.of(new Money(PREVIOUS_PRICE, CURRENCY)));

        assertTrue(equalPriceAlerts.isEmpty());

        Offer higherPriceOffer = offer(HIGHER_PRICE);

        List<Alert> higherPriceAlerts = evaluator.evaluate(
                product, checkResult(higherPriceOffer), Optional.of(new Money(PREVIOUS_PRICE, CURRENCY)));

        assertTrue(higherPriceAlerts.isEmpty());

        List<Alert> firstObservationAlerts =
                evaluator.evaluate(product, checkResult(lowerPriceOffer), Optional.empty());

        assertTrue(firstObservationAlerts.isEmpty());
    }

    @Test
    @DisplayName("История цен создаётся, дополняется и отдаёт предыдущую лучшую цену")
    void priceHistoryIsPersisted() throws IOException {

        Path historyFile = tempDir.resolve("history.json");

        // Первый запуск: записываем первоначальное наблюдение.
        PriceHistory firstHistory = new PriceHistory(historyFile);

        Money firstPrice = new Money(739_000L, CURRENCY);

        firstHistory.add(new PriceHistoryEntry(PRODUCT_ID, firstPrice, FIRST_OBSERVATION, false));

        firstHistory.save();

        assertTrue(Files.exists(historyFile));

        PriceHistory secondHistory = new PriceHistory(historyFile);

        assertEquals(Optional.of(firstPrice), secondHistory.previousBestPrice(PRODUCT_ID, CURRENCY));

        secondHistory.add(new PriceHistoryEntry(PRODUCT_ID, new Money(699_900L, "USD"), SECOND_OBSERVATION, false));

        secondHistory.add(new PriceHistoryEntry(PRODUCT_ID, new Money(729_000L, CURRENCY), THIRD_OBSERVATION, true));

        secondHistory.save();

        PriceHistory restoredHistory = new PriceHistory(historyFile);

        assertEquals(Optional.of(firstPrice), restoredHistory.previousBestPrice(PRODUCT_ID, CURRENCY));

        assertEquals(Optional.of(new Money(699_900L, "USD")), restoredHistory.previousBestPrice(PRODUCT_ID, "USD"));

        assertEquals(Optional.empty(), restoredHistory.previousBestPrice("unknown-product", CURRENCY));

        JsonNode persistedEntries = new ObjectMapper().readTree(Files.readString(historyFile, StandardCharsets.UTF_8));

        assertEquals(3, persistedEntries.size());
        assertTrue(persistedEntries.get(2).get("degraded").asBoolean());
        assertEquals(
                739_000L,
                persistedEntries.get(0).get("bestPrice").get("amountMinor").asLong());

        assertEquals(
                729_000L,
                persistedEntries.get(2).get("bestPrice").get("amountMinor").asLong());
    }

    @Test
    @DisplayName("JSON-отчёт содержит все обязательные поля")
    void jsonReportIsComplete() throws IOException {

        Path reportFile = tempDir.resolve("report.json");

        Offer bestOffer = new Offer(
                PRODUCT_ID,
                PROVIDER_A_ID,
                PRODUCT_TITLE,
                new Money(CURRENT_PRICE, CURRENCY),
                PRODUCT_URL,
                true,
                DELIVERY_DAYS);

        Offer secondOffer = new Offer(
                PRODUCT_ID,
                PROVIDER_B_ID,
                PRODUCT_TITLE,
                new Money(749_000L, CURRENCY),
                "https://partner-b.example/headphones-x",
                true,
                3);

        ProviderError providerError = new ProviderError(PROVIDER_C_ID, "HTTP 500", HTTP_SERVER_ERROR);

        Alert alert = new Alert(PRODUCT_ID, AlertType.TARGET_PRICE_REACHED, bestOffer.price(), PROVIDER_A_ID);

        ProductReport productReport = new ProductReport(
                PRODUCT_ID,
                CheckStatus.DEGRADED,
                List.of(bestOffer, secondOffer),
                bestOffer,
                List.of(providerError),
                List.of(alert));

        Instant generatedAt = Instant.parse("2026-12-20T18:30:45Z");

        RunReport runReport = new RunReport(generatedAt, List.of(productReport));

        new ReportWriter().write(runReport, reportFile, ReportFormat.JSON);

        assertTrue(Files.exists(reportFile));

        ObjectMapper mapper = new ObjectMapper();

        var json = mapper.readTree(Files.readString(reportFile, StandardCharsets.UTF_8));

        assertTrue(json.hasNonNull("generatedAt"));
        assertTrue(json.has("products"));

        assertEquals(generatedAt.toString(), json.get("generatedAt").asText());

        var products = json.get("products");

        assertEquals(1, products.size());

        var product = products.get(0);

        assertEquals(PRODUCT_ID, product.get("productId").asText());

        assertEquals("DEGRADED", product.get("status").asText());

        assertTrue(product.has("offers"));
        assertTrue(product.has("bestOffer"));
        assertTrue(product.has("providerErrors"));
        assertTrue(product.has("alerts"));

        assertEquals(2, product.get("offers").size());

        assertEquals(PROVIDER_A_ID, product.get("bestOffer").get("providerId").asText());

        assertEquals(
                CURRENT_PRICE,
                product.get("bestOffer").get("price").get("amountMinor").asLong());

        assertEquals(1, product.get("providerErrors").size());

        assertEquals(
                PROVIDER_C_ID,
                product.get("providerErrors").get(0).get("providerId").asText());

        assertEquals(
                HTTP_SERVER_ERROR,
                product.get("providerErrors").get(0).get("statusCode").asInt());

        assertEquals(1, product.get("alerts").size());

        assertEquals(
                "target_price_reached", product.get("alerts").get(0).get("type").asText());

        assertEquals(
                PROVIDER_A_ID, product.get("alerts").get(0).get("providerId").asText());
    }

    @Test
    @DisplayName("Алерт с --notify-file: файл создан или дополнен, в нём товар, цена и провайдер")
    void notificationFileIsWritten() throws IOException {

        var server = MockPartnerServer.start(0);

        try {
            int port = server.getAddress().getPort();

            Path configFile = writeConfig(port, false);

            Path historyFile = tempDir.resolve("history.json");

            Path notificationFile = tempDir.resolve("alerts.log");

            CliRunner.Result firstRun = CliRunner.run(
                    tempDir,
                    null,
                    "--config",
                    configFile.toString(),
                    "--product",
                    "coffee-machine",
                    "--history",
                    historyFile.toString(),
                    "--notify-file",
                    notificationFile.toString());

            assertEquals(0, firstRun.exitCode(), firstRun.toString());
            assertTrue(Files.exists(notificationFile));

            CliRunner.Result secondRun = CliRunner.run(
                    tempDir,
                    null,
                    "--config",
                    configFile.toString(),
                    "--product",
                    "coffee-machine",
                    "--history",
                    historyFile.toString(),
                    "--notify-file",
                    notificationFile.toString());

            assertEquals(0, secondRun.exitCode(), secondRun.toString());

            String content = Files.readString(notificationFile, StandardCharsets.UTF_8);

            assertTrue(content.contains("target_price_reached"));
            assertTrue(content.contains("product=coffee-machine"));
            assertTrue(content.contains("price=34900.00 RUB"));
            assertTrue(content.contains("provider=provider-a"));

            long notificationCount = content.lines()
                    .filter(line -> line.contains("target_price_reached"))
                    .count();

            assertEquals(2L, notificationCount);

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    @Test
    @DisplayName("Коды возврата: 0 при частичной деградации, 2 при некорректном вызове")
    void exitCodesFollowTheContract() throws IOException {

        var server = MockPartnerServer.start(0);

        try {
            int port = server.getAddress().getPort();

            Path configFile = writeConfig(port, true);

            Path historyFile = tempDir.resolve("history.json");

            CliRunner.Result degradedRun = CliRunner.run(
                    tempDir,
                    null,
                    "--config",
                    configFile.toString(),
                    "--product",
                    "coffee-machine",
                    "--history",
                    historyFile.toString());

            assertEquals(0, degradedRun.exitCode(), degradedRun.toString());

            CliRunner.Result invalidRun = CliRunner.run(tempDir, null, "--config", configFile.toString());

            assertEquals(2, invalidRun.exitCode(), invalidRun.toString());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    private static Offer offer(long amountMinor) {
        return new Offer(
                PRODUCT_ID,
                PROVIDER_A_ID,
                PRODUCT_TITLE,
                new Money(amountMinor, CURRENCY),
                PRODUCT_URL,
                true,
                DELIVERY_DAYS);
    }

    private static CheckResult checkResult(Offer offer) {
        return new CheckResult(List.of(offer), List.of(), Optional.of(offer), List.of(offer.providerId()));
    }

    private Path writeConfig(int port, boolean failProviderB) throws IOException {

        String baseUrl = "http://localhost:" + port;

        String providerBUrl = baseUrl + "/provider-b/offers";

        if (failProviderB) {
            providerBUrl += "?mode=500";
        }

        String config = """
                {
                  "timeoutMs": %d,
                  "retryCount": %d,
                  "currency": "RUB",
                  "providers": [
                    {
                      "id": "provider-a",
                      "url": "%s/provider-a/offers"
                    },
                    {
                      "id": "provider-b",
                      "url": "%s"
                    },
                    {
                      "id": "provider-c",
                      "url": "%s/provider-c/offers"
                    }
                  ],
                  "products": [
                    {
                      "id": "coffee-machine",
                      "targetPriceMinor": 3500000
                    }
                  ]
                }
                """.formatted(TIMEOUT_MS, NO_RETRIES, baseUrl, providerBUrl, baseUrl);

        Path configFile = tempDir.resolve("config.json");

        Files.writeString(configFile, config, StandardCharsets.UTF_8);

        return configFile;
    }
}
