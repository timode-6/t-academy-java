package academy.dealradar.config;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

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

        if (providers.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Список провайдеров не должен содержать null");
        }

        if (products.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Список товаров не должен содержать null");
        }

        providers = List.copyOf(providers);
        products = List.copyOf(products);

        validateUniqueIds(providers, ProviderConfig::id, "провайдера");
        validateUniqueIds(products, ProductConfig::id, "продукта");
    }

    private static <T> void validateUniqueIds(List<T> items, Function<T, String> idExtractor, String entityName) {

        Set<String> ids = new HashSet<>();

        for (T item : items) {
            String id = idExtractor.apply(item);

            if (!ids.add(id)) {
                throw new IllegalArgumentException("Повторяющийся ID " + entityName + ": " + id);
            }
        }
    }
}
