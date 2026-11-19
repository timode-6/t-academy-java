package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ComparisonDeltaCalculatorTest {

    private final ComparisonDeltaCalculator calculator = new ComparisonDeltaCalculator();

    @Test
    void calculatesDeltasForAllMetrics() {
        ReportData main = new ReportData(
                List.of("access.log"),
                100,
                Map.of(200, 80L, 404, 20L),
                Map.of(),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 500, 400));

        ComparisonReport result =
                calculator.calculate(main, 150, new ResponseSizeReport(125.0, 700, 600), Map.of(200, 100L, 500, 50L));

        ComparisonDeltaReport delta = result.delta();

        assertThat(result.totalRequestsCount()).isEqualTo(150);

        assertThat(delta.totalRequests().absolute()).isEqualByComparingTo("50");
        assertThat(delta.totalRequests().percentage()).isEqualByComparingTo("50.00");

        assertThat(delta.averageResponseSize().absolute()).isEqualByComparingTo("25.0");
        assertThat(delta.averageResponseSize().percentage()).isEqualByComparingTo("25.00");

        assertThat(delta.maxResponseSize().absolute()).isEqualByComparingTo("200");
        assertThat(delta.p95ResponseSize().absolute()).isEqualByComparingTo("200");

        assertThat(delta.responseCodes()).containsOnlyKeys(200, 404, 500);
        assertThat(delta.responseCodes().get(200).absolute()).isEqualByComparingTo("20");
        assertThat(delta.responseCodes().get(404).absolute()).isEqualByComparingTo("-20");
        assertThat(delta.responseCodes().get(500).absolute()).isEqualByComparingTo("50");
        assertThat(delta.responseCodes().get(500).percentage()).isNull();
    }

    @Test
    void handlesZeroMainValues() {
        ReportData main = new ReportData(
                List.of("access.log"), 0, Map.of(), Map.of(), Map.of(), List.of(), new ResponseSizeReport(0.0, 0, 0));

        ComparisonReport result =
                calculator.calculate(main, 10, new ResponseSizeReport(50.0, 100, 80), Map.of(500, 10L));

        ComparisonDeltaReport delta = result.delta();

        assertThat(delta.totalRequests().percentage()).isNull();
        assertThat(delta.averageResponseSize().percentage()).isNull();
        assertThat(delta.maxResponseSize().percentage()).isNull();
        assertThat(delta.p95ResponseSize().percentage()).isNull();
        assertThat(delta.responseCodes().get(500).percentage()).isNull();
    }

    @Test
    void handlesEmptyPeriods() {
        ReportData main = new ReportData(
                List.of("access.log"), 0, Map.of(), Map.of(), Map.of(), List.of(), new ResponseSizeReport(0.0, 0, 0));

        ComparisonReport result = calculator.calculate(main, 0, new ResponseSizeReport(0.0, 0, 0), Map.of());

        ComparisonDeltaReport delta = result.delta();

        assertThat(delta.totalRequests().absolute()).isEqualByComparingTo("0");
        assertThat(delta.totalRequests().percentage()).isNull();
        assertThat(delta.averageResponseSize().absolute()).isEqualByComparingTo("0");
        assertThat(delta.responseCodes()).isEmpty();
    }
}
