package academy.incidentradar.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.LogAnalyzer;
import academy.incidentradar.filter.DateFilter;
import academy.incidentradar.model.LogRecord;
import academy.incidentradar.parser.LogParser;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.stats.Statistics;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/** Обязательные тесты: разбор строки лога. */
@DisplayName("MR2. Парсер строки лога")
class LogParsingTest {
    private final LogParser parser = new LogParser();

    @Test
    @DisplayName("Эталонная строка разбирается на корректные поля")
    void referenceLineIsParsedCorrectly() {

        String line = "93.180.71.3 - - [17/May/2015:08:05:32 +0000] "
                + "\"GET /downloads/product_1 HTTP/1.1\" 304 0 "
                + "\"-\" \"Debian APT-HTTP/1.3\"";

        Optional<LogRecord> result = parser.parse(line);

        assertTrue(result.isPresent());
        LogRecord record = result.orElseThrow();

        assertEquals("93.180.71.3", record.ip());
        assertEquals(304, record.statusCode());
        assertEquals(0L, record.responseSize());
        assertEquals(OffsetDateTime.parse("2015-05-17T08:05:32Z"), record.timestamp());
    }

    @Test
    @DisplayName("Метод, ресурс и протокол разбираются в три отдельных поля")
    void requestIsSplitIntoThreeFields() {
        String line = "93.180.71.3 - - [17/May/2015:08:05:32 +0000] "
                + "\"GET /downloads/product_1 HTTP/1.1\" 304 0 "
                + "\"-\" \"Debian APT-HTTP/1.3\"";

        LogRecord record = parser.parse(line).orElseThrow();

        assertEquals("GET", record.method());
        assertEquals("/downloads/product_1", record.resource());
        assertEquals("HTTP/1.1", record.protocol());
        assertEquals(OffsetDateTime.parse("2015-05-17T08:05:32Z"), record.timestamp());
    }

    @Test
    @DisplayName("Битая строка пропускается с warning'ом, программа не падает")
    void malformedLineIsSkippedWithWarning() throws IOException {
        Logger logger = (Logger) LoggerFactory.getLogger(LogAnalyzer.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        String malformedLine = "this is not a valid log line";
        String invalidDateLine = "127.0.0.1 - - [НЕ-ДАТА] \"GET /index.html HTTP/1.1\" 200 1024 \"-\" \"test-agent\"";
        String validLine = "127.0.0.1 - - [17/May/2015:08:05:32 +0000] "
                + "\"GET /index.html HTTP/1.1\" 200 1024 "
                + "\"-\" \"test-agent\"";

        try {
            LogSource source = new LogSource() {
                @Override
                public void readLines(Consumer<String> consumer) {
                    consumer.accept(malformedLine);
                    consumer.accept(invalidDateLine);
                    consumer.accept(validLine);
                }

                @Override
                public List<String> getFiles() {
                    return List.of();
                }
            };

            LogAnalyzer analyzer = new LogAnalyzer(parser, new DateFilter(null, null));
            Statistics statistics = analyzer.analyze(source);

            assertEquals(1, statistics.getTotalRequests());

            assertEquals(2, appender.list.size());
            assertTrue(appender.list.stream()
                    .allMatch(event -> event.getLevel() == Level.WARN
                            && event.getFormattedMessage().contains("skipped malformed log line")));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }
}
