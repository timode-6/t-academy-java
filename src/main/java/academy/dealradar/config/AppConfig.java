package academy.dealradar.config;

import java.util.List;

public record AppConfig(
        int timeoutMs, int retryCount, String currency, List<ProviderConfig> providers, List<ProductConfig> products) {

    public AppConfig {
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("Таймаут должен быть положительным");
        }

        if (retryCount < 0) {
            throw new IllegalArgumentException("Количество повторов не может быть отрицательным");
        }

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Валюта должна быть задана");
        }

        if (providers == null || providers.isEmpty()) {
            throw new IllegalArgumentException("Список провайдеров не должен быть пустым");
        }

        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Список товаров не должен быть пустым");
        }

        providers = List.copyOf(providers);
        products = List.copyOf(products);
    }
}
