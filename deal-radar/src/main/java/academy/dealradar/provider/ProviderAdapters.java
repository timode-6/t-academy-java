package academy.dealradar.provider;

import java.util.Map;

public final class ProviderAdapters {

    private static final Map<String, ProviderAdapter> ADAPTERS = Map.of(
            "provider-a", new ProviderAAdapter(),
            "provider-b", new ProviderBAdapter(),
            "provider-c", new ProviderCAdapter());

    private ProviderAdapters() {}

    public static ProviderAdapter require(String providerId) {
        ProviderAdapter adapter = ADAPTERS.get(providerId);
        if (adapter == null) {
            var supported = ADAPTERS.keySet().stream().sorted().toList();
            throw new IllegalArgumentException(
                    "Неизвестный провайдер: " + providerId + ". Поддерживаются " + supported);
        }
        return adapter;
    }
}
