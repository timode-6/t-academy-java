package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MetricDeltaTest {

    @Test
    void calculatesPositiveDelta() {
        MetricDelta delta = MetricDelta.between(100, 150);

        assertThat(delta.absolute()).isEqualByComparingTo("50");
        assertThat(delta.percentage()).isEqualByComparingTo("50.00");
    }

    @Test
    void calculatesNegativeDelta() {
        MetricDelta delta = MetricDelta.between(100, 75);

        assertThat(delta.absolute()).isEqualByComparingTo("-25");
        assertThat(delta.percentage()).isEqualByComparingTo("-25.00");
    }

    @Test
    void roundsPercentageToTwoDecimalPlaces() {
        MetricDelta delta = MetricDelta.between(3, 4);

        assertThat(delta.absolute()).isEqualByComparingTo("1");
        assertThat(delta.percentage()).isEqualByComparingTo("33.33");
    }

    @Test
    void returnsNullPercentageWhenMainValueIsZero() {
        MetricDelta delta = MetricDelta.between(0, 10);

        assertThat(delta.absolute()).isEqualByComparingTo("10");
        assertThat(delta.percentage()).isNull();
    }

    @Test
    void returnsZeroDeltaWhenValuesAreEqual() {
        MetricDelta delta = MetricDelta.between(100, 100);

        assertThat(delta.absolute()).isEqualByComparingTo("0");
        assertThat(delta.percentage()).isEqualByComparingTo("0.00");
    }

    @Test
    void returnsNullPercentageWhenBothValuesAreZero() {
        MetricDelta delta = MetricDelta.between(0, 0);

        assertThat(delta.absolute()).isEqualByComparingTo("0");
        assertThat(delta.percentage()).isNull();
    }

    @Test
    void roundsHalfUp() {
        MetricDelta delta = MetricDelta.between(8, 9);

        assertThat(delta.absolute()).isEqualByComparingTo("1");
        assertThat(delta.percentage()).isEqualByComparingTo("12.50");
    }
}
