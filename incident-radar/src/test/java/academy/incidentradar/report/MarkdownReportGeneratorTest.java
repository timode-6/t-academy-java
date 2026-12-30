package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.model.LogRecord;
import academy.incidentradar.stats.ResourceCount;
import academy.incidentradar.stats.Statistics;
import java.time.OffsetDateTime;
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
                Map.of(),
                Map.of(),
                List.of(new ResourceCount("/a|b", 1)),
                new ResponseSizeReport(100.0, 100, 100));

        String markdown = new MarkdownReportGenerator().generate(reportData);

        assertThat(markdown).contains("| /a\\|b | 1 |");
    }

    @Test
    void displaysUnknownStatusNameForUnrecognizedCode() {
        ReportData data = new ReportData(
                List.of("access.log"),
                1,
                Map.of(777, 1L),
                Map.of(),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 100, 100));

        String report = new MarkdownReportGenerator().generate(data);

        assertThat(report).contains("| 777 Неизвестный код | 1 |");
    }

    @Test
    void displaysResponseCodesInAscendingOrder() {
        ReportData reportData = new ReportData(
                List.of("access.log"),
                4,
                Map.of(200, 2L, 404, 1L, 500, 1L),
                Map.of(),
                Map.of(),
                List.of(new ResourceCount("/a", 2), new ResourceCount("/b", 1)),
                new ResponseSizeReport(100.0, 200, 150));

        String report = new MarkdownReportGenerator().generate(reportData);

        String row200 = "| 200 OK | 2 |";
        String row404 = "| 404 Not Found | 1 |";
        String row500 = "| 500 Internal Server Error | 1 |";

        assertThat(report).contains(row200, row404, row500);

        assertThat(report.indexOf(row200)).isLessThan(report.indexOf(row404));
        assertThat(report.indexOf(row404)).isLessThan(report.indexOf(row500));
    }

    @Test
    void displaysProtocolsInSortedOrder() {
        ReportData reportData = new ReportData(
                List.of("access.log"),
                3,
                Map.of(200, 3L),
                Map.of("HTTP/2.0", 1L, "HTTP/1.1", 2L),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 100, 100));

        String report = new MarkdownReportGenerator().generate(reportData);

        String http11 = "| HTTP/1.1 | 2 |";
        String http20 = "| HTTP/2.0 | 1 |";

        assertThat(report).contains(http11, http20);
        assertThat(report.indexOf(http11)).isLessThan(report.indexOf(http20));
    }

    @Test
    void escapesPipeInProtocolName() {
        ReportData reportData = new ReportData(
                List.of("access.log"),
                1,
                Map.of(200, 1L),
                Map.of("HTTP|1.1", 1L),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 100, 100));

        String report = new MarkdownReportGenerator().generate(reportData);

        assertThat(report).contains("| HTTP\\|1.1 | 1 |");
    }

    @Test
    void displaysRequestsByDayOfWeekInRussianAndInOrder() {
        Statistics statistics = new Statistics();

        statistics.add(new LogRecord(
                "127.0.0.1", OffsetDateTime.parse("2025-03-01T10:00:00Z"), "GET", "/first", "HTTP/1.1", 200, 100));

        statistics.add(new LogRecord(
                "127.0.0.1", OffsetDateTime.parse("2025-03-02T10:00:00Z"), "GET", "/second", "HTTP/1.1", 200, 100));

        ReportData reportData = ReportData.from(statistics, List.of());

        String report = new MarkdownReportGenerator().generate(reportData);

        String monday = "| понедельник | 0 |";
        String saturday = "| суббота | 1 |";
        String sunday = "| воскресенье | 1 |";

        assertThat(report).contains(monday, saturday, sunday);
        assertThat(report.indexOf(monday)).isLessThan(report.indexOf(saturday));
        assertThat(report.indexOf(saturday)).isLessThan(report.indexOf(sunday));
        assertThat(report).contains("| вторник | 0 |", "| среда | 0 |", "| четверг | 0 |", "| пятница | 0 |");
    }

    @Test
    void omitsComparisonSectionWhenComparisonIsNull() {
        ReportData reportData = ReportData.from(new Statistics(), List.of());

        String report = new MarkdownReportGenerator().generate(reportData);

        assertThat(report).doesNotContain("## Сравнение периодов");
    }

    @Test
    void displaysComparisonStatisticsAndDeltas() {
        ReportData main = new ReportData(
                List.of("access.log"),
                10,
                Map.of(200, 10L),
                Map.of(),
                Map.of(),
                List.of(),
                new ResponseSizeReport(100.0, 200, 150));

        ReportData reportData =
                withComparison(main, 5, new ResponseSizeReport(80.0, 120, 100), Map.of(200, 4L, 404, 1L));

        String report = new MarkdownReportGenerator().generate(reportData);

        assertThat(report)
                .contains("## Сравнение периодов")
                .contains("| Всего запросов | 10 | 5 | -5 | -50.00% |")
                .contains("| Средний размер ответа (байты) | 100.00 | 80.00 | -20.00 | -20.00% |")
                .contains("| Максимальный размер ответа (байты) | 200 | 120 | -80 | -40.00% |")
                .contains("| p95 размера ответа (байты) | 150 | 100 | -50 | -33.33% |")
                .contains("| 200 OK | 10 | 4 | -6 | -60.00% |")
                .contains("| 404 Not Found | 0 | 1 | +1 | N/A |");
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
}
