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

    @Test
    void displaysUnknownStatusNameForUnrecognizedCode() {
        ReportData data = new ReportData(
                List.of("access.log"), 1, Map.of(777, 1L), List.of(), new ResponseSizeReport(100.0, 100, 100));

        String report = new MarkdownReportGenerator().generate(data);

        assertThat(report).contains("| 777 Неизвестный код | 1 |");
    }

    @Test
    void displaysResponseCodesInAscendingOrder() {
        ReportData data = new ReportData(
                List.of("access.log"),
                3,
                Map.of(
                        500, 1L,
                        200, 1L,
                        404, 1L),
                List.of(),
                new ResponseSizeReport(100.0, 100, 100));

        String report = new MarkdownReportGenerator().generate(data);

        assertThat(report).contains("| 200 OK | 1 |", "| 404 Not Found | 1 |", "| 500 Internal Server Error | 1 |");

        assertThat(report.indexOf("| 200 OK | 1 |")).isLessThan(report.indexOf("| 404 Not Found | 1 |"));
        assertThat(report.indexOf("| 404 Not Found | 1 |"))
                .isLessThan(report.indexOf("| 500 Internal Server Error | 1 |"));
    }
}
