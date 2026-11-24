package academy.incidentradar.report;

import academy.incidentradar.LogAnalyzer.AnalysisResult;
import academy.incidentradar.stats.ResourceCount;
import academy.incidentradar.stats.Statistics;
import java.time.DayOfWeek;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

public record ReportData(
        List<String> files,
        long totalRequestsCount,
        Map<Integer, Long> responseCodes,
        Map<String, Long> protocols,
        Map<DayOfWeek, Long> requestsByDayOfWeek,
        List<ResourceCount> resources,
        ResponseSizeReport responseSizeInBytes,
        @Nullable ComparisonReport comparison) {

    public ReportData {
        files = List.copyOf(files);
        responseCodes = Collections.unmodifiableMap(new TreeMap<>(responseCodes));
        protocols = Collections.unmodifiableMap(new TreeMap<>(protocols));
        requestsByDayOfWeek = Collections.unmodifiableMap(new TreeMap<>(requestsByDayOfWeek));
        resources = List.copyOf(resources);
    }

    public ReportData(
            List<String> files,
            long totalRequestsCount,
            Map<Integer, Long> responseCodes,
            Map<String, Long> protocols,
            Map<DayOfWeek, Long> requestsByDayOfWeek,
            List<ResourceCount> resources,
            ResponseSizeReport responseSizeInBytes) {
        this(
                files,
                totalRequestsCount,
                responseCodes,
                protocols,
                requestsByDayOfWeek,
                resources,
                responseSizeInBytes,
                null);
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
                        .map(resource -> new ResourceCount(resource.resource(), resource.count()))
                        .toList(),
                responseSize);
    }

    public static ReportData from(AnalysisResult result, List<String> files) {
        ReportData mainReport = from(result.main(), files);
        Statistics comparison = result.comparison();

        ResponseSizeReport comparisonSize = new ResponseSizeReport(
                comparison.getAverageResponseSize().orElse(0.0),
                comparison.getMaxResponseSize().orElse(0L),
                comparison.getP95ResponseSize().orElse(0L));

        ComparisonReport comparisonReport = new ComparisonDeltaCalculator()
                .calculate(mainReport, comparison.getTotalRequests(), comparisonSize, comparison.getResponseCodes());

        return new ReportData(
                mainReport.files(),
                mainReport.totalRequestsCount(),
                mainReport.responseCodes(),
                mainReport.protocols(),
                mainReport.requestsByDayOfWeek(),
                mainReport.resources(),
                mainReport.responseSizeInBytes(),
                comparisonReport);
    }
}
