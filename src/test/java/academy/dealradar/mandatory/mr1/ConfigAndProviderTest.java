package academy.dealradar.mandatory.mr1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.config.ProviderConfig;
import academy.dealradar.domain.Money;
import academy.dealradar.mock.MockPartnerServer;
import academy.dealradar.provider.ProviderAClient;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: конфиг и первый провайдер. */
@DisplayName("MR1. Конфиг и один провайдер")
class ConfigAndProviderTest {

    private static ProviderConfig provider() {
        return new ProviderConfig("provider-a", URI.create("http://localhost:8085/provider-a/offers"));
    }

    private static ProductConfig product() {
        return new ProductConfig("headphones-x", 700000L);
    }

    @Test
    @DisplayName("Пустой список товаров или провайдеров отклоняется")
    void emptyProductsOrProvidersAreRejected() {
        assertThrows(
                IllegalArgumentException.class, () -> new AppConfig(2000, 2, "RUB", List.of(provider()), List.of()));

        assertThrows(
                IllegalArgumentException.class, () -> new AppConfig(2000, 2, "RUB", List.of(), List.of(product())));
    }

    @Test
    @DisplayName("timeoutMs <= 0 и retryCount < 0 отклоняются")
    void invalidTimeoutOrRetryIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AppConfig(0, 2, "RUB", List.of(provider()), List.of(product())));

        assertThrows(
                IllegalArgumentException.class,
                () -> new AppConfig(2000, -1, "RUB", List.of(provider()), List.of(product())));
    }

    @Test
    @DisplayName("Отрицательная цена и пустая валюта отклоняются")
    void invalidMoneyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Money(-100L, "RUB"));

        assertThrows(IllegalArgumentException.class, () -> new Money(100L, ""));
    }

    @Test
    @DisplayName("Запрос к одному провайдеру выполняется, ответ превращается в Offer")
    void singleProviderResponseBecomesOffer() throws IOException, InterruptedException {
        HttpServer server = MockPartnerServer.start(0);

        try {
            int port = server.getAddress().getPort();

            var provider =
                    new ProviderConfig("provider-a", URI.create("http://localhost:" + port + "/provider-a/offers"));

            var client = new ProviderAClient();
            var offer = client.fetchOptional(provider, "headphones-x").orElseThrow();

            assertEquals("headphones-x", offer.productId());
            assertEquals("provider-a", offer.providerId());
            assertEquals("Наушники X (a)", offer.title());
            assertEquals(new Money(749000L, "RUB"), offer.price());
            assertEquals("https://partner-a.example/headphones-x", offer.url());
            assertEquals(true, offer.available());
            assertEquals(2, offer.deliveryDays());

        } finally {
            server.stop(0);
        }
    }
}
