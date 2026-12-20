package academy.dealradar.history;

import academy.dealradar.domain.Money;
import java.time.Instant;

public record PriceHistoryEntry(String productId, Money bestPrice, Instant observedAt, boolean degraded) {

    public PriceHistoryEntry {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }

        if (bestPrice == null) {
            throw new IllegalArgumentException("Лучшая цена должна быть задана");
        }

        if (observedAt == null) {
            throw new IllegalArgumentException("Время наблюдения должно быть задано");
        }
    }
}
