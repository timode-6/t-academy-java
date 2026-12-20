package academy.dealradar.report;

import academy.dealradar.domain.Alert;
import academy.dealradar.domain.CheckStatus;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public record ProductReport(
        String productId,
        CheckStatus status,
        List<Offer> offers,
        @Nullable Offer bestOffer,
        List<ProviderError> providerErrors,
        List<Alert> alerts) {

    public ProductReport {
        validateRequiredFields(productId, status, offers, providerErrors, alerts);

        validateNoNullElements(offers, providerErrors, alerts);

        validateProductOwnership(productId, offers, bestOffer, alerts);

        offers = List.copyOf(offers);
        providerErrors = List.copyOf(providerErrors);
        alerts = List.copyOf(alerts);
    }

    private static void validateRequiredFields(
            String productId,
            CheckStatus status,
            List<Offer> offers,
            List<ProviderError> providerErrors,
            List<Alert> alerts) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }

        if (status == null) {
            throw new IllegalArgumentException("Статус проверки должен быть задан");
        }

        if (offers == null) {
            throw new IllegalArgumentException("Список предложений не должен быть null");
        }

        if (providerErrors == null) {
            throw new IllegalArgumentException("Список ошибок провайдеров не должен быть null");
        }

        if (alerts == null) {
            throw new IllegalArgumentException("Список уведомлений не должен быть null");
        }
    }

    private static void validateNoNullElements(
            List<Offer> offers, List<ProviderError> providerErrors, List<Alert> alerts) {

        if (offers.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Список предложений не должен содержать null");
        }

        if (providerErrors.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Список ошибок провайдеров не должен содержать null");
        }

        if (alerts.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Список уведомлений не должен содержать null");
        }
    }

    private static void validateProductOwnership(
            String productId, List<Offer> offers, @Nullable Offer bestOffer, List<Alert> alerts) {

        if (bestOffer != null && !bestOffer.productId().equals(productId)) {
            throw new IllegalArgumentException("Лучшее предложение относится к другому товару");
        }

        if (offers.stream().anyMatch(offer -> !offer.productId().equals(productId))) {
            throw new IllegalArgumentException("Список предложений содержит другой товар");
        }

        if (alerts.stream().anyMatch(alert -> !alert.productId().equals(productId))) {
            throw new IllegalArgumentException("Список уведомлений содержит другой товар");
        }
    }
}
