package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.stats.Statistics;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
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
}
