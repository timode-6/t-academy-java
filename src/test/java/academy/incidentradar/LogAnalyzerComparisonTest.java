package academy.incidentradar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.incidentradar.filter.DateFilter;
import academy.incidentradar.parser.LogParser;
import academy.incidentradar.source.LogSource;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Сравнение периодов при анализе логов")
class LogAnalyzerComparisonTest {

    private static final List<String> LOG_LINES = List.of(
            createLogLine("17/May/2015:08:05:32 +0000", "/first", 200, 100),
            createLogLine("18/May/2015:08:05:32 +0000", "/second", 404, 200),
            createLogLine("19/May/2015:08:05:32 +0000", "/third", 500, 300));

    @Test
    @DisplayName("Пересекающиеся периоды получают общую запись")
    void overlappingPeriodsAreAnalyzedIndependently() throws IOException {
        InMemoryLogSource source = new InMemoryLogSource(LOG_LINES);
        LogAnalyzer analyzer = new LogAnalyzer(
                new LogParser(), new DateFilter(LocalDate.parse("2015-05-17"), LocalDate.parse("2015-05-18")));

        LogAnalyzer.AnalysisResult result = analyzer.analyzeWithComparison(
                source, new DateFilter(LocalDate.parse("2015-05-18"), LocalDate.parse("2015-05-19")));

        assertEquals(2, result.main().getTotalRequests());
        assertEquals(2, result.comparison().getTotalRequests());

        assertEquals(1L, result.main().getResponseCodes().get(404));
        assertEquals(1L, result.comparison().getResponseCodes().get(404));

        assertEquals(1, source.getReadCount());
    }

    @Test
    @DisplayName("Непересекающиеся периоды анализируются независимо")
    void nonOverlappingPeriodsAreAnalyzedIndependently() throws IOException {
        InMemoryLogSource source = new InMemoryLogSource(LOG_LINES);
        LogAnalyzer analyzer = new LogAnalyzer(
                new LogParser(), new DateFilter(LocalDate.parse("2015-05-17"), LocalDate.parse("2015-05-17")));

        LogAnalyzer.AnalysisResult result = analyzer.analyzeWithComparison(
                source, new DateFilter(LocalDate.parse("2015-05-19"), LocalDate.parse("2015-05-19")));

        assertEquals(1, result.main().getTotalRequests());
        assertEquals(1, result.comparison().getTotalRequests());

        assertEquals(1L, result.main().getResponseCodes().get(200));
        assertEquals(1L, result.comparison().getResponseCodes().get(500));

        assertEquals(1, source.getReadCount());
    }

    private static String createLogLine(String timestamp, String resource, int statusCode, long responseSize) {
        return "127.0.0.1 - - [" + timestamp + "] \"GET " + resource
                + " HTTP/1.1\" " + statusCode + " " + responseSize
                + " \"-\" \"test-agent\"";
    }

    private static final class InMemoryLogSource implements LogSource {

        private final List<String> lines;
        private int readCount;

        private InMemoryLogSource(List<String> lines) {
            this.lines = lines;
        }

        @Override
        public void readLines(java.util.function.Consumer<String> consumer) {
            readCount++;
            lines.forEach(consumer);
        }

        @Override
        public List<String> getFiles() {
            return List.of();
        }

        private int getReadCount() {
            return readCount;
        }
    }
}
