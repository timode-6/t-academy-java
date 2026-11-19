package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MetricDeltaFormatterTest {

    @Test
    void formatsAverageWithTwoDecimalPlaces() {
        assertThat(MetricDeltaFormatter.formatAverage(12.5)).isEqualTo("12.50");
        assertThat(MetricDeltaFormatter.formatAverage(12.0)).isEqualTo("12.00");
    }

    @Test
    void formatsPositiveAbsoluteDeltaWithPlusSign() {
        MetricDelta delta = new MetricDelta(new BigDecimal("10.00"), BigDecimal.ZERO);

        assertThat(MetricDeltaFormatter.formatAbsoluteDelta(delta)).isEqualTo("+10");
    }

    @Test
    void formatsNegativeAbsoluteDeltaWithoutExtraZeros() {
        MetricDelta delta = new MetricDelta(new BigDecimal("-10.500"), BigDecimal.ZERO);

        assertThat(MetricDeltaFormatter.formatAbsoluteDelta(delta)).isEqualTo("-10.5");
    }

    @Test
    void formatsZeroAbsoluteDeltaWithoutSign() {
        MetricDelta delta = new MetricDelta(BigDecimal.ZERO, BigDecimal.ZERO);

        assertThat(MetricDeltaFormatter.formatAbsoluteDelta(delta)).isEqualTo("0");
    }

    @Test
    void formatsAverageDeltaWithTwoDecimalPlacesAndSign() {
        MetricDelta positive = new MetricDelta(new BigDecimal("10"), BigDecimal.ZERO);
        MetricDelta negative = new MetricDelta(new BigDecimal("-10"), BigDecimal.ZERO);

        assertThat(MetricDeltaFormatter.formatAverageDelta(positive)).isEqualTo("+10.00");
        assertThat(MetricDeltaFormatter.formatAverageDelta(negative)).isEqualTo("-10.00");
    }

    @Test
    void formatsPercentageDeltaWithTwoDecimalPlacesAndSign() {
        MetricDelta positive = new MetricDelta(new BigDecimal("10"), new BigDecimal("12.5"));
        MetricDelta negative = new MetricDelta(new BigDecimal("-10"), new BigDecimal("-12.5"));
        MetricDelta zero = new MetricDelta(BigDecimal.ZERO, BigDecimal.ZERO);

        assertThat(MetricDeltaFormatter.formatPercentageDelta(positive)).isEqualTo("+12.50%");
        assertThat(MetricDeltaFormatter.formatPercentageDelta(negative)).isEqualTo("-12.50%");
        assertThat(MetricDeltaFormatter.formatPercentageDelta(zero)).isEqualTo("0.00%");
    }

    @Test
    void formatsMissingPercentageAsNotAvailable() {
        MetricDelta delta = new MetricDelta(BigDecimal.ONE, null);

        assertThat(MetricDeltaFormatter.formatPercentageDelta(delta)).isEqualTo("N/A");
    }
}
