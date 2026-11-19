package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.stats.Statistics;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MarkdownReportGeneratorTest {

    @Test
    void markdownReportUsesZeroesForEmptyStatistics() {
        ReportData reportData = ReportData.from(new Statistics(), List.of());

        String markdown = new MarkdownReportGenerator().generate(reportData);

        assertThat(markdown)
                .contains("| Всего запросов | 0 |")
                .contains("| Среднее | 0.00 |")
                .contains("| Максимум | 0 |")
                .contains("| p95 | 0 |");
    }

    @Test
    void escapesPipeInResourceName() {
        ReportData reportData = new ReportData(
                List.of("access.log"),
                1,
                Map.of(200, 1L),
                List.of(new ResourceReport("/a|b", 1)),
                new ResponseSizeReport(100.0, 100, 100));

        String markdown = new MarkdownReportGenerator().generate(reportData);

        assertThat(markdown).contains("| /a\\|b | 1 |");
    }
}
