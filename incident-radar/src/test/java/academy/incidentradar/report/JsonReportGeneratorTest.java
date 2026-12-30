package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.model.LogRecord;
import academy.incidentradar.stats.Statistics;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JsonReportGeneratorTest {

    @Test
    void jsonReportUsesZeroesForEmptyStatistics() throws Exception {
        ReportData reportData = ReportData.from(new Statistics(), List.of());

        String json = new JsonReportGenerator().generate(reportData);

        JsonNode root = new ObjectMapper().readTree(json);
        JsonNode responseSize = root.get("responseSizeInBytes");

        assertThat(root.get("totalRequestsCount").asLong()).isZero();
        assertThat(responseSize.get("average").asDouble()).isZero();
        assertThat(responseSize.get("max").asLong()).isZero();
        assertThat(responseSize.get("p95").asLong()).isZero();
    }

    @Test
    void includesProtocolsInJsonReport() throws Exception {
        ReportData reportData = new ReportData(
                List.of("access.log"),
                3,
                Map.of(200, 3L),
                Map.of("HTTP/1.1", 2L, "HTTP/2.0", 1L),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 100, 100));

        String json = new JsonReportGenerator().generate(reportData);

        JsonNode root = new ObjectMapper().readTree(json);
        JsonNode protocols = root.get("protocols");

        assertThat(protocols.get("HTTP/1.1").asLong()).isEqualTo(2);
        assertThat(protocols.get("HTTP/2.0").asLong()).isEqualTo(1);
    }

    @Test
    void includesRequestsByDayOfWeekInJsonReport() throws Exception {
        Statistics statistics = new Statistics();

        statistics.add(new LogRecord(
                "127.0.0.1", OffsetDateTime.parse("2025-03-01T10:00:00Z"), "GET", "/first", "HTTP/1.1", 200, 100));

        statistics.add(new LogRecord(
                "127.0.0.1", OffsetDateTime.parse("2025-03-02T10:00:00Z"), "GET", "/second", "HTTP/1.1", 200, 100));

        ReportData reportData = ReportData.from(statistics, List.of());

        String json = new JsonReportGenerator().generate(reportData);

        JsonNode root = new ObjectMapper().readTree(json);
        JsonNode weekdays = root.get("requestsByDayOfWeek");

        assertThat(weekdays.get("SATURDAY").asLong()).isEqualTo(1);
        assertThat(weekdays.get("SUNDAY").asLong()).isEqualTo(1);
        assertThat(weekdays.get("MONDAY").asLong()).isZero();
        assertThat(weekdays.size()).isEqualTo(7);
    }

    @Test
    void omitsComparisonWhenItIsNull() throws Exception {
        ReportData reportData = ReportData.from(new Statistics(), List.of());

        String json = new JsonReportGenerator().generate(reportData);

        JsonNode root = new ObjectMapper().readTree(json);

        assertThat(root.has("comparison")).isFalse();
    }

    @Test
    void includesComparisonInJsonReport() throws Exception {
        ReportData main = new ReportData(
                List.of("access.log"),
                10,
                Map.of(200, 10L),
                Map.of("HTTP/1.1", 10L),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 200, 150));

        ReportData reportData =
                withComparison(main, 5, new ResponseSizeReport(80.0, 120, 100), Map.of(200, 4L, 404, 1L));

        String json = new JsonReportGenerator().generate(reportData);

        JsonNode root = new ObjectMapper().readTree(json);
        JsonNode comparison = root.get("comparison");

        assertThat(comparison.get("totalRequestsCount").asLong()).isEqualTo(5);
        assertThat(comparison.get("responseSizeInBytes").get("average").asDouble())
                .isEqualTo(80.0);
        assertThat(comparison.get("responseSizeInBytes").get("max").asLong()).isEqualTo(120);
        assertThat(comparison.get("responseSizeInBytes").get("p95").asLong()).isEqualTo(100);

        assertThat(comparison.has("delta")).isTrue();
    }

    @Test
    void includesComparisonDeltasInJsonReport() throws Exception {
        ReportData main = new ReportData(
                List.of("access.log"),
                10,
                Map.of(200, 10L),
                Map.of("HTTP/1.1", 10L),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 200, 150));

        ReportData reportData =
                withComparison(main, 15, new ResponseSizeReport(120.0, 300, 190), Map.of(200, 8L, 404, 1L));

        String json = new JsonReportGenerator().generate(reportData);

        JsonNode root = new ObjectMapper().readTree(json);
        JsonNode comparisonDelta = root.get("comparison").get("delta");

        assertThat(comparisonDelta.get("totalRequests").get("absolute").asLong())
                .isEqualTo(5);
        assertThat(comparisonDelta.get("totalRequests").get("percentage").asDouble())
                .isEqualTo(50.00);

        assertThat(comparisonDelta.get("averageResponseSize").get("absolute").asDouble())
                .isEqualTo(20.0);
        assertThat(comparisonDelta.get("averageResponseSize").get("percentage").asDouble())
                .isEqualTo(20.00);

        assertThat(comparisonDelta.get("maxResponseSize").get("absolute").asLong())
                .isEqualTo(100);
        assertThat(comparisonDelta.get("p95ResponseSize").get("absolute").asLong())
                .isEqualTo(40);

        assertThat(comparisonDelta
                        .get("responseCodes")
                        .get("200")
                        .get("absolute")
                        .asLong())
                .isEqualTo(-2);
        assertThat(comparisonDelta
                        .get("responseCodes")
                        .get("200")
                        .get("percentage")
                        .asDouble())
                .isEqualTo(-20.00);

        JsonNode zeroBaseDelta = comparisonDelta.get("responseCodes").get("404");
        assertThat(zeroBaseDelta.get("absolute").asLong()).isEqualTo(1);
        assertThat(zeroBaseDelta.has("percentage")).isFalse();
    }

    private ReportData withComparison(
            ReportData main, long totalRequests, ResponseSizeReport responseSize, Map<Integer, Long> responseCodes) {

        ComparisonReport comparison =
                new ComparisonDeltaCalculator().calculate(main, totalRequests, responseSize, responseCodes);

        return new ReportData(
                main.files(),
                main.totalRequestsCount(),
                main.responseCodes(),
                main.protocols(),
                main.requestsByDayOfWeek(),
                main.resources(),
                main.responseSizeInBytes(),
                comparison);
    }

    @Test
    void includesFilesInJsonReport() throws Exception {
        ReportData reportData = ReportData.from(new Statistics(), List.of("access.log", "error.log"));

        String json = new JsonReportGenerator().generate(reportData);

        JsonNode root = new ObjectMapper().readTree(json);

        assertThat(root.get("files")).extracting(JsonNode::asText).containsExactly("access.log", "error.log");
    }
}
