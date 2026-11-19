package academy.incidentradar.report;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class ComparisonDeltaCalculator {

    public ComparisonReport calculate(
            ReportData main,
            long comparisonTotalRequests,
            ResponseSizeReport comparisonSize,
            Map<Integer, Long> comparisonCodes) {

        ResponseSizeReport mainSize = main.responseSizeInBytes();

        ComparisonDeltaReport delta = new ComparisonDeltaReport(
                MetricDelta.between(main.totalRequestsCount(), comparisonTotalRequests),
                MetricDelta.between(
                        BigDecimal.valueOf(mainSize.average()), BigDecimal.valueOf(comparisonSize.average())),
                MetricDelta.between(mainSize.max(), comparisonSize.max()),
                MetricDelta.between(mainSize.p95(), comparisonSize.p95()),
                calculateResponseCodeDeltas(main.responseCodes(), comparisonCodes));

        return new ComparisonReport(comparisonTotalRequests, comparisonSize, comparisonCodes, delta);
    }

    private Map<Integer, MetricDelta> calculateResponseCodeDeltas(
            Map<Integer, Long> mainCodes, Map<Integer, Long> comparisonCodes) {

        Set<Integer> allCodes = new HashSet<>(mainCodes.keySet());
        allCodes.addAll(comparisonCodes.keySet());

        Map<Integer, MetricDelta> deltas = new TreeMap<>();

        for (Integer code : allCodes) {
            long mainCount = mainCodes.getOrDefault(code, 0L);
            long comparisonCount = comparisonCodes.getOrDefault(code, 0L);

            deltas.put(code, MetricDelta.between(mainCount, comparisonCount));
        }

        return deltas;
    }
}
