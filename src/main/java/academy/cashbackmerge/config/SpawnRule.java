package academy.cashbackmerge.config;

import java.math.BigDecimal;
import java.util.Objects;

/** Правило появления плитки */
public record SpawnRule(int cashback, BigDecimal probability) {
    /** Не больше 9 знаков после запятой */
    public static final int MAX_PROBABILITY_SCALE = 9;

    public SpawnRule {
        Objects.requireNonNull(probability, "В spawn-правиле не задана вероятность (поле probability)");
        if (cashback <= 0) {
            throw new IllegalArgumentException("Номинал плитки должен быть положительным, получено " + cashback);
        }
        if (probability.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Вероятность плитки " + cashback + "% должна быть положительной, получено " + probability);
        }
        int scale = probability.stripTrailingZeros().scale();
        if (scale > MAX_PROBABILITY_SCALE) {
            throw new IllegalArgumentException("Вероятность плитки " + cashback + "% задана с точностью " + scale
                    + " знаков после запятой, поддерживается не больше " + MAX_PROBABILITY_SCALE);
        }
    }
}
