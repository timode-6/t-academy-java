package academy.dealradar.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.config.ProviderConfig;
import academy.dealradar.mock.MockPartnerServer;
import academy.dealradar.service.PriceChecker;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: устойчивость к отказам партнёров. */
@DisplayName("MR2. Устойчивость")
class ResilienceTest {

    private static final int DYNAMIC_PORT = 0;
    private static final int STOP_DELAY_SECONDS = 0;

    private static final int TIMEOUT_MS = 2000;
    private static final int NO_RETRIES = 0;
    private static final int RETRY_COUNT = 1;
    private static final int HTTP_OK = 200;
    private static final int HTTP_SERVER_ERROR = 500;
    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    private static final int RETRIES_FOR_EXHAUSTION = 2;
    private static final int EXPECTED_REQUEST_COUNT = RETRIES_FOR_EXHAUSTION + 1;
    private static final int EXPECTED_ERROR_COUNT = 1;
    private static final int EXPECTED_OFFER_COUNT = 2;
    private static final int SLOW_PROVIDER_TIMEOUT_MS = 500;

    private static final String PROVIDER_B_ID = "provider-b";
    private static final String PROVIDER_C_ID = "provider-c";

    private static final String PROVIDER_ID = "provider-a";
    private static final String PRODUCT_ID = "headphones-x";
    private static final String CURRENCY = "RUB";

    private static final int PARALLEL_PROVIDER_COUNT = 3;
    private static final int HTTP_SERVICE_UNAVAILABLE = 503;
    private static final long PARALLEL_WAIT_SECONDS = 3L;

    @Test
    @DisplayName("Долгий ответ обрывается по timeout, остальные провайдеры обработаны")
    void slowProviderIsTimedOut() throws IOException, InterruptedException {
        var server = MockPartnerServer.start(DYNAMIC_PORT);

        try {
            int port = server.getAddress().getPort();
            String baseUrl = "http://localhost:" + port;

            var providerA = new ProviderConfig(PROVIDER_ID, URI.create(baseUrl + "/provider-a/offers?mode=slow"));

            var providerB = new ProviderConfig(PROVIDER_B_ID, URI.create(baseUrl + "/provider-b/offers"));

            var providerC = new ProviderConfig(PROVIDER_C_ID, URI.create(baseUrl + "/provider-c/offers"));

            var product = new ProductConfig(PRODUCT_ID, 700_000L);

            var config = new AppConfig(
                    SLOW_PROVIDER_TIMEOUT_MS,
                    NO_RETRIES,
                    CURRENCY,
                    List.of(providerA, providerB, providerC),
                    List.of(product));

            var result = new PriceChecker().check(config, product);

            assertEquals(EXPECTED_OFFER_COUNT, result.offers().size());
            assertEquals(EXPECTED_ERROR_COUNT, result.providerErrors().size());

            assertEquals(PROVIDER_ID, result.providerErrors().getFirst().providerId());

            assertEquals(null, result.providerErrors().getFirst().statusCode());

            assertEquals(List.of(PROVIDER_B_ID, PROVIDER_C_ID), result.successfulProviderIds());

            assertEquals(PROVIDER_C_ID, result.bestOffer().orElseThrow().providerId());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    @Test
    @DisplayName("Retry: первый ответ 500, второй 200 — оффер попадает в результат")
    void retryRecoversFromServerError() throws IOException, InterruptedException {
        AtomicInteger requestCount = new AtomicInteger();

        String successResponse = """
            {
              "title": "Наушники X (a)",
              "price": 749000,
              "currency": "RUB",
              "deliveryDays": 2,
              "inStock": true,
              "link": "https://partner-a.example/headphones-x"
            }
            """;

        HttpServer server = HttpServer.create(new InetSocketAddress(DYNAMIC_PORT), 0);

        server.createContext("/offers", exchange -> {
            int attempt = requestCount.incrementAndGet();

            int status = attempt == 1 ? HTTP_SERVER_ERROR : HTTP_OK;

            String body = attempt == 1 ? "{\"error\":\"temporary failure\"}" : successResponse;

            byte[] response = body.getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(status, response.length);

            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });

        server.start();

        try {
            int port = server.getAddress().getPort();

            var provider = new ProviderConfig(PROVIDER_ID, URI.create("http://localhost:" + port + "/offers"));

            var product = new ProductConfig(PRODUCT_ID, 700_000L);

            var config = new AppConfig(TIMEOUT_MS, RETRY_COUNT, CURRENCY, List.of(provider), List.of(product));

            var result = new PriceChecker().check(config, product);

            assertEquals(2, requestCount.get());
            assertEquals(1, result.offers().size());
            assertTrue(result.providerErrors().isEmpty());

            assertEquals(PROVIDER_ID, result.bestOffer().orElseThrow().providerId());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    @Test
    @DisplayName("Ошибка 429 не теряется и попадает в отчёт")
    void tooManyRequestsIsReported() throws IOException, InterruptedException {
        AtomicInteger requestCount = new AtomicInteger();

        HttpServer server = HttpServer.create(new InetSocketAddress(DYNAMIC_PORT), 0);

        server.createContext("/offers", exchange -> {
            requestCount.incrementAndGet();

            byte[] response = """
                {"error":"too many requests"}
                """.getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(HTTP_TOO_MANY_REQUESTS, response.length);

            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });

        server.start();

        try {
            int port = server.getAddress().getPort();

            var provider = new ProviderConfig(PROVIDER_ID, URI.create("http://localhost:" + port + "/offers"));

            var product = new ProductConfig(PRODUCT_ID, 700_000L);

            var config =
                    new AppConfig(TIMEOUT_MS, RETRIES_FOR_EXHAUSTION, CURRENCY, List.of(provider), List.of(product));

            var result = new PriceChecker().check(config, product);

            assertEquals(EXPECTED_REQUEST_COUNT, requestCount.get());
            assertTrue(result.offers().isEmpty());
            assertTrue(result.successfulProviderIds().isEmpty());

            assertEquals(EXPECTED_ERROR_COUNT, result.providerErrors().size());

            var error = result.providerErrors().getFirst();

            assertEquals(PROVIDER_ID, error.providerId());
            assertEquals(HTTP_TOO_MANY_REQUESTS, error.statusCode());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    @Test
    @DisplayName("Деградация: A и C работают, B отвечает 500 — запуск успешен")
    void partialDegradationStillSucceeds() throws IOException, InterruptedException {
        var server = MockPartnerServer.start(DYNAMIC_PORT);

        try {
            int port = server.getAddress().getPort();
            String baseUrl = "http://localhost:" + port;

            var providerA = new ProviderConfig(PROVIDER_ID, URI.create(baseUrl + "/provider-a/offers"));

            var providerB = new ProviderConfig(PROVIDER_B_ID, URI.create(baseUrl + "/provider-b/offers?mode=500"));

            var providerC = new ProviderConfig(PROVIDER_C_ID, URI.create(baseUrl + "/provider-c/offers"));

            var product = new ProductConfig(PRODUCT_ID, 700_000L);

            var config = new AppConfig(
                    TIMEOUT_MS, NO_RETRIES, CURRENCY, List.of(providerA, providerB, providerC), List.of(product));

            var result = new PriceChecker().check(config, product);

            assertEquals(EXPECTED_OFFER_COUNT, result.offers().size());
            assertEquals(EXPECTED_ERROR_COUNT, result.providerErrors().size());

            var error = result.providerErrors().getFirst();

            assertEquals(PROVIDER_B_ID, error.providerId());
            assertEquals(Integer.valueOf(HTTP_SERVER_ERROR), error.statusCode());

            assertEquals(List.of(PROVIDER_ID, PROVIDER_C_ID), result.successfulProviderIds());

            assertEquals(PROVIDER_C_ID, result.bestOffer().orElseThrow().providerId());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }

    @Test
    @DisplayName("Провайдеры опрашиваются параллельно, а не по очереди")
    void providersAreQueriedInParallel() throws IOException, InterruptedException {
        var arrivals = new CountDownLatch(PARALLEL_PROVIDER_COUNT);
        Set<String> receivedPaths = ConcurrentHashMap.newKeySet();

        HttpServer server = HttpServer.create(new InetSocketAddress(DYNAMIC_PORT), 0);

        var serverExecutor = Executors.newVirtualThreadPerTaskExecutor();
        server.setExecutor(serverExecutor);

        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            receivedPaths.add(path);
            arrivals.countDown();

            try {
                boolean allArrived = arrivals.await(PARALLEL_WAIT_SECONDS, TimeUnit.SECONDS);

                if (!allArrived) {
                    respond(exchange, HTTP_SERVICE_UNAVAILABLE, "{\"error\":\"parallel request timeout\"}");
                    return;
                }

                String body =
                        switch (path) {
                            case "/provider-a/offers" -> """
                        {
                          "title": "Наушники A",
                          "price": 749000,
                          "currency": "RUB",
                          "deliveryDays": 2,
                          "inStock": true,
                          "link": "https://partner-a.example/headphones-x"
                        }
                        """;

                            case "/provider-b/offers" -> """
                        {
                          "items": [{
                            "name": "Наушники B",
                            "cost": {
                              "amount": 739000,
                              "currencyCode": "RUB"
                            },
                            "shipping": {
                              "days": 5
                            },
                            "available": true,
                            "url": "https://partner-b.example/headphones-x"
                          }]
                        }
                        """;

                            case "/provider-c/offers" -> """
                        {
                          "offers": [{
                            "caption": "Наушники C",
                            "price_rub_minor": 739000,
                            "in_stock": true,
                            "delivery_days": 3,
                            "deeplink": "https://partner-c.example/headphones-x"
                          }]
                        }
                        """;

                            default -> throw new IOException("Неизвестный endpoint: " + path);
                        };

                respond(exchange, HTTP_OK, body);

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IOException("Ожидание запросов прервано", exception);
            }
        });

        server.start();

        try {
            int port = server.getAddress().getPort();
            String baseUrl = "http://localhost:" + port;

            var providerA = new ProviderConfig(PROVIDER_ID, URI.create(baseUrl + "/provider-a/offers"));

            var providerB = new ProviderConfig(PROVIDER_B_ID, URI.create(baseUrl + "/provider-b/offers"));

            var providerC = new ProviderConfig(PROVIDER_C_ID, URI.create(baseUrl + "/provider-c/offers"));

            var product = new ProductConfig(PRODUCT_ID, 700_000L);

            var config = new AppConfig(
                    TIMEOUT_MS, NO_RETRIES, CURRENCY, List.of(providerA, providerB, providerC), List.of(product));

            var result = new PriceChecker().check(config, product);

            assertEquals(0L, arrivals.getCount());

            assertEquals(Set.of("/provider-a/offers", "/provider-b/offers", "/provider-c/offers"), receivedPaths);

            assertEquals(PARALLEL_PROVIDER_COUNT, result.offers().size());
            assertTrue(result.providerErrors().isEmpty());

            assertEquals(List.of(PROVIDER_ID, PROVIDER_B_ID, PROVIDER_C_ID), result.successfulProviderIds());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
            serverExecutor.close();
        }
    }

    private static void respond(HttpExchange exchange, int statusCode, String body) throws IOException {

        byte[] response = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(statusCode, response.length);

        try (var output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
