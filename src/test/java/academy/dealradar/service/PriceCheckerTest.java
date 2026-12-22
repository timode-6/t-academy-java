package academy.dealradar.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.config.ProviderConfig;
import academy.dealradar.mock.MockPartnerServer;
import academy.dealradar.provider.ProviderAdapter;
import academy.dealradar.provider.ProviderAdapters;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PriceCheckerTest {

    private static final ProductConfig PRODUCT = new ProductConfig("headphones-x", 700_000L);

    private static HttpServer server;

    @BeforeAll
    static void startServer() throws IOException {
        server = MockPartnerServer.start(0);
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);

        if (server.getExecutor() instanceof ExecutorService executor) {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("При сбое адаптера A сохраняются HTTP-статус A и предложение B")
    void isolatesUnexpectedAdapterFailure() throws InterruptedException {
        ProviderAdapter broken = (json, productId, providerId) -> {
            throw new UnsupportedOperationException("Сбой адаптера A");
        };

        var checker =
                new PriceChecker(id -> "provider-a".equals(id) ? broken : ProviderAdapters.require(id), Thread::sleep);

        var config = config(0, provider("provider-a", ""), provider("provider-b", ""));

        var result = checker.check(config, PRODUCT);

        assertEquals(List.of("provider-b"), result.successfulProviderIds());

        assertEquals("provider-b", result.bestOffer().orElseThrow().providerId());

        assertEquals(1, result.providerErrors().size());

        var error = result.providerErrors().getFirst();

        assertEquals("provider-a", error.providerId());
        assertEquals(Integer.valueOf(200), error.statusCode());
        assertEquals("Сбой адаптера A", error.reason());
    }

    @Test
    @DisplayName("При 429 пауза удваивается до двух секунд и после последней попытки ожидания нет")
    void capsBackoffAndStopsWhenRetriesAreExhausted() throws InterruptedException {
        List<Long> pauses = new ArrayList<>();

        var checker = new PriceChecker(ProviderAdapters::require, pauses::add);

        var config = config(7, provider("provider-a", "?mode=429"));

        var result = checker.check(config, PRODUCT);

        assertEquals(List.of(100L, 200L, 400L, 800L, 1600L, 2000L, 2000L), pauses);

        assertEquals(Integer.valueOf(429), result.providerErrors().getFirst().statusCode());
    }

    @Test
    @DisplayName("При 404 паузы нет")
    void doesNotBackOffForNotFound() throws InterruptedException {
        List<Long> pauses = new ArrayList<>();

        var checker = new PriceChecker(ProviderAdapters::require, pauses::add);

        var unknown = new ProductConfig("missing", 0L);

        var config = new AppConfig(2000, 2, "RUB", List.of(provider("provider-a", "")), List.of(unknown));

        var result = checker.check(config, unknown);

        assertTrue(pauses.isEmpty());

        assertEquals(Integer.valueOf(404), result.providerErrors().getFirst().statusCode());
    }

    @Test
    @DisplayName("Прерывание паузы после 500 прерывает всю проверку")
    void propagatesInterruptionDuringBackoff() {
        var checker = new PriceChecker(ProviderAdapters::require, delay -> {
            throw new InterruptedException("Повтор отменён");
        });

        var config = config(1, provider("provider-a", "?mode=500"));

        var error = assertThrows(InterruptedException.class, () -> checker.check(config, PRODUCT));

        assertEquals("Повтор отменён", error.getMessage());
    }

    private static ProviderConfig provider(String id, String query) {
        String baseUrl = "http://localhost:" + server.getAddress().getPort();

        return new ProviderConfig(id, URI.create(baseUrl + "/" + id + "/offers" + query));
    }

    private static AppConfig config(int retries, ProviderConfig... providers) {

        return new AppConfig(2000, retries, "RUB", List.of(providers), List.of(PRODUCT));
    }
}
