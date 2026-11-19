package academy.incidentradar.report;

import academy.incidentradar.stats.Statistics;
import java.time.DayOfWeek;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public record ReportData(
        List<String> files,
        long totalRequestsCount,
        Map<Integer, Long> responseCodes,
        Map<String, Long> protocols,
        Map<DayOfWeek, Long> requestsByDayOfWeek,
        List<ResourceReport> resources,
        ResponseSizeReport responseSizeInBytes) {

    public ReportData {
        files = List.copyOf(files);
        responseCodes = Collections.unmodifiableMap(new TreeMap<>(responseCodes));
        protocols = Collections.unmodifiableMap(new TreeMap<>(protocols));
        requestsByDayOfWeek = Collections.unmodifiableMap(new TreeMap<>(requestsByDayOfWeek));
        resources = List.copyOf(resources);
    }

    public static ReportData from(Statistics statistics, List<String> files) {
        ResponseSizeReport responseSize = new ResponseSizeReport(
                statistics.getAverageResponseSize().orElse(0.0),
                statistics.getMaxResponseSize().orElse(0L),
                statistics.getP95ResponseSize().orElse(0L));

        return new ReportData(
                files,
                statistics.getTotalRequests(),
                statistics.getResponseCodes(),
                statistics.getProtocols(),
                statistics.getRequestsByDayOfWeek(),
                statistics.getTopResources().stream()
                        .map(resource -> new ResourceReport(resource.resource(), resource.count()))
                        .toList(),
                responseSize);
    }
}
