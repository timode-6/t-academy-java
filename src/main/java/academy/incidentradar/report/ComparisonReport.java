package academy.incidentradar.report;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public record ComparisonReport(
        long totalRequestsCount,
        ResponseSizeReport responseSizeInBytes,
        Map<Integer, Long> responseCodes,
        ComparisonDeltaReport delta) {

    public ComparisonReport {
        responseCodes = Collections.unmodifiableMap(new TreeMap<>(responseCodes));
    }
}
