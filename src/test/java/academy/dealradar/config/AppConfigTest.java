package academy.dealradar.config;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class AppConfigTest {
    private static final ProductConfig PRODUCT = new ProductConfig("headphones-x", 700_000L);
    private static final ProviderConfig PROVIDER =
            new ProviderConfig("provider-a", URI.create("https://a.example/offers"));

    @Test
    @DisplayName("Два товара с одинаковым ID отклоняются даже при разных целевых ценах")
    void rejectsDuplicateProductIds() {
        var duplicate = new ProductConfig(PRODUCT.id(), 650_000L);

        assertThrows(
                IllegalArgumentException.class,
                () -> new AppConfig(2000, 0, "RUB", List.of(PROVIDER), List.of(PRODUCT, duplicate)));
    }

    @Test
    @DisplayName("Два провайдера с одинаковым ID отклоняются даже при разных адресах")
    void rejectsDuplicateProviderIds() {
        var duplicate = new ProviderConfig(PROVIDER.id(), URI.create("https://b.example/offers"));

        assertThrows(
                IllegalArgumentException.class,
                () -> new AppConfig(2000, 0, "RUB", List.of(PROVIDER, duplicate), List.of(PRODUCT)));
    }
}
