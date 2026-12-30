package academy.dealradar.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.config.ProviderConfig;
import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import academy.dealradar.mock.MockPartnerServer;
import academy.dealradar.provider.ProviderAAdapter;
import academy.dealradar.provider.ProviderBAdapter;
import academy.dealradar.provider.ProviderCAdapter;
import academy.dealradar.service.PriceChecker;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: адаптеры под три формата партнёров. */
@DisplayName("MR2. Адаптеры форматов")
class AdapterTest {

    private static final String PRODUCT_ID = "headphones-x";
    private static final String PROVIDER_ID = "provider-a";
    private static final String TITLE = "Наушники X (a)";
    private static final String CURRENCY = "RUB";
    private static final String URL = "https://partner-a.example/headphones-x";

    private static final long PRICE_MINOR = 749_000L;
    private static final int DELIVERY_DAYS = 2;

    private static final int DYNAMIC_PORT = 0;
    private static final int STOP_DELAY_SECONDS = 0;
    private static final int TIMEOUT_MS = 2_000;
    private static final int NO_RETRIES = 0;
    private static final int HTTP_OK_STATUS_CODE = 200;

    private static final String PROVIDER_B_ID = "provider-b";
    private static final String PROVIDER_C_ID = "provider-c";

    @Test
    @DisplayName("Формат провайдера A превращается в Offer")
    void adapterAProducesOffer() {

        String json = """
            {
              "title": "Наушники X (a)",
              "price": 749000,
              "currency": "RUB",
              "deliveryDays": 2,
              "inStock": true,
              "link": "https://partner-a.example/headphones-x"
            }
            """;

        var adapter = new ProviderAAdapter();

        var offers = adapter.parse(json, PRODUCT_ID, PROVIDER_ID);

        var expected =
                new Offer(PRODUCT_ID, PROVIDER_ID, TITLE, new Money(PRICE_MINOR, CURRENCY), URL, true, DELIVERY_DAYS);

        assertEquals(List.of(expected), offers);
    }

    @Test
    @DisplayName("Формат провайдера B превращается в Offer")
    void adapterBProducesOffer() {
        String json = """
            {
              "items": [
                {
                  "name": "Наушники X (b)",
                  "cost": {
                    "amount": 739000,
                    "currencyCode": "RUB"
                  },
                  "shipping": {
                    "days": 5
                  },
                  "available": true,
                  "url": "https://partner-b.example/headphones-x"
                },
                {
                  "name": "Другой товар",
                  "cost": {
                    "amount": 125050,
                    "currencyCode": "USD"
                  },
                  "shipping": {
                    "days": 7
                  },
                  "available": false,
                  "url": "https://partner-b.example/other"
                }
              ]
            }
            """;

        var offers = new ProviderBAdapter().parse(json, PRODUCT_ID, "provider-b");

        var expected = List.of(
                new Offer(
                        PRODUCT_ID,
                        "provider-b",
                        "Наушники X (b)",
                        new Money(739000L, "RUB"),
                        "https://partner-b.example/headphones-x",
                        true,
                        5),
                new Offer(
                        PRODUCT_ID,
                        "provider-b",
                        "Другой товар",
                        new Money(125050L, "USD"),
                        "https://partner-b.example/other",
                        false,
                        7));

        assertEquals(expected, offers);
    }

    @Test
    @DisplayName("Формат провайдера C превращается в Offer")
    void adapterCProducesOffer() {
        String json = """
            {
              "offers": [
                {
                  "caption": "Наушники X (c)",
                  "price_rub_minor": 739000,
                  "in_stock": true,
                  "delivery_days": 3,
                  "deeplink": "https://partner-c.example/headphones-x"
                }
              ]
            }
            """;

        var offers = new ProviderCAdapter().parse(json, PRODUCT_ID, "provider-c");

        var expected = new Offer(
                PRODUCT_ID,
                "provider-c",
                "Наушники X (c)",
                new Money(739000L, "RUB"),
                "https://partner-c.example/headphones-x",
                true,
                3);

        assertEquals(List.of(expected), offers);
    }

    @Test
    @DisplayName("Битый JSON от провайдера не роняет программу")
    void invalidJsonDoesNotCrash() throws IOException, InterruptedException {
        var server = MockPartnerServer.start(DYNAMIC_PORT);

        try {
            int port = server.getAddress().getPort();
            String baseUrl = "http://localhost:" + port;

            var providerA = new ProviderConfig(PROVIDER_ID, URI.create(baseUrl + "/provider-a/offers"));

            var providerB =
                    new ProviderConfig(PROVIDER_B_ID, URI.create(baseUrl + "/provider-b/offers?mode=invalid-json"));

            var providerC = new ProviderConfig(PROVIDER_C_ID, URI.create(baseUrl + "/provider-c/offers"));

            var product = new ProductConfig(PRODUCT_ID, 700_000L);

            var config = new AppConfig(
                    TIMEOUT_MS, NO_RETRIES, CURRENCY, List.of(providerA, providerB, providerC), List.of(product));

            var result = new PriceChecker().check(config, product);

            assertEquals(2, result.offers().size());
            assertEquals(1, result.providerErrors().size());

            assertEquals(PROVIDER_B_ID, result.providerErrors().getFirst().providerId());

            assertEquals(HTTP_OK_STATUS_CODE, result.providerErrors().getFirst().statusCode());

            assertEquals(List.of(PROVIDER_ID, PROVIDER_C_ID), result.successfulProviderIds());

            assertEquals(PROVIDER_C_ID, result.bestOffer().orElseThrow().providerId());

        } finally {
            server.stop(STOP_DELAY_SECONDS);
        }
    }
}
