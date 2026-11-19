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
}
