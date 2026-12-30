package academy.dealradar.domain;

import java.util.List;
import java.util.Optional;

public record CheckResult(
        List<Offer> offers,
        List<ProviderError> providerErrors,
        Optional<Offer> bestOffer,
        List<String> successfulProviderIds) {

    public CheckResult {
        if (bestOffer == null) {
            throw new IllegalArgumentException("Результат выбора не должен быть null");
        }

        offers = List.copyOf(offers);
        providerErrors = List.copyOf(providerErrors);
        successfulProviderIds = List.copyOf(successfulProviderIds);

        if (successfulProviderIds.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("ID успешного провайдера не должен быть пустым");
        }
    }
}
