package academy.incidentradar.report;

import java.math.RoundingMode;
import java.util.Locale;

final class MetricDeltaFormatter {

    private MetricDeltaFormatter() {}

    static String formatAverage(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    static String formatAbsoluteDelta(MetricDelta delta) {
        return formatSignedValue(
                delta.absolute().stripTrailingZeros().toPlainString(),
                delta.absolute().signum());
    }

    static String formatAverageDelta(MetricDelta delta) {
        return formatSignedValue(
                delta.absolute().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                delta.absolute().signum());
    }

    static String formatPercentageDelta(MetricDelta delta) {
        if (delta.percentage() == null) {
            return "N/A";
        }

        String value = delta.percentage().setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";

        return formatSignedValue(value, delta.percentage().signum());
    }

    private static String formatSignedValue(String value, int signum) {
        return signum > 0 ? "+" + value : value;
    }
}
