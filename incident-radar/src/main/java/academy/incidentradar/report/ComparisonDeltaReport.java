package academy.incidentradar.report;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public record ComparisonDeltaReport(
        MetricDelta totalRequests,
        MetricDelta averageResponseSize,
        MetricDelta maxResponseSize,
        MetricDelta p95ResponseSize,
        Map<Integer, MetricDelta> responseCodes) {

    public ComparisonDeltaReport {
        responseCodes = Collections.unmodifiableMap(new TreeMap<>(responseCodes));
    }
}
