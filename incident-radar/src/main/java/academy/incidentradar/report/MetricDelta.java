package academy.incidentradar.report;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.jspecify.annotations.Nullable;

public record MetricDelta(BigDecimal absolute, @Nullable BigDecimal percentage) {

    private static final int PERCENT_MULTIPLIER = 100;
    private static final int PERCENT_SCALE = 2;

    public static MetricDelta between(long main, long comparison) {
        return between(BigDecimal.valueOf(main), BigDecimal.valueOf(comparison));
    }

    public static MetricDelta between(BigDecimal main, BigDecimal comparison) {
        BigDecimal absolute = comparison.subtract(main);

        if (main.compareTo(BigDecimal.ZERO) == 0) {
            return new MetricDelta(absolute, null);
        }

        BigDecimal percentage = absolute.multiply(BigDecimal.valueOf(PERCENT_MULTIPLIER))
                .divide(main, PERCENT_SCALE, RoundingMode.HALF_UP);

        return new MetricDelta(absolute, percentage);
    }
}
