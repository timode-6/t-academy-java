package academy.cashbackmerge.config;

import java.math.BigDecimal;
import java.util.Objects;

/** Правило появления плитки */
public record SpawnRule(int cashback, BigDecimal probability) {

    public SpawnRule {
        Objects.requireNonNull(probability, "probability");
        if (cashback <= 0) {
            throw new IllegalArgumentException("Номинал плитки должен быть положительным, получено " + cashback);
        }
        if (probability.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Вероятность плитки " + cashback + "% должна быть положительной, получено " + probability);
        }
    }
}
