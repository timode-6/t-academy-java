package academy.dealradar.service;

import academy.dealradar.config.ProductConfig;
import academy.dealradar.domain.Alert;
import academy.dealradar.domain.AlertType;
import academy.dealradar.domain.CheckResult;
import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AlertEvaluator {

    public List<Alert> evaluate(ProductConfig product, CheckResult checkResult, Optional<Money> previousBestPrice) {

        if (product == null) {
            throw new IllegalArgumentException("Конфигурация товара не должна быть null");
        }

        if (checkResult == null) {
            throw new IllegalArgumentException("Результат проверки не должен быть null");
        }

        if (previousBestPrice == null) {
            throw new IllegalArgumentException("Предыдущая цена не должна быть null");
        }

        Optional<Offer> bestOffer = checkResult.bestOffer();

        if (bestOffer.isEmpty()) {
            return List.of();
        }

        Offer offer = bestOffer.get();
        Money currentPrice = offer.price();

        if (!offer.productId().equals(product.id())) {
            throw new IllegalArgumentException("Результат проверки относится к другому товару");
        }

        if (previousBestPrice.isPresent() && !previousBestPrice.get().currency().equals(currentPrice.currency())) {
            throw new IllegalArgumentException("Нельзя сравнивать цены в разных валютах");
        }

        List<Alert> alerts = new ArrayList<>();

        if (currentPrice.amountMinor() <= product.targetPriceMinor()) {
            alerts.add(new Alert(product.id(), AlertType.TARGET_PRICE_REACHED, currentPrice, offer.providerId()));
        }

        if (previousBestPrice.isPresent()
                && currentPrice.amountMinor() < previousBestPrice.get().amountMinor()) {

            alerts.add(new Alert(product.id(), AlertType.PRICE_DROP, currentPrice, offer.providerId()));
        }

        return List.copyOf(alerts);
    }
}
