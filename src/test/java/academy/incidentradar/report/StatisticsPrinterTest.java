package academy.incidentradar.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.incidentradar.model.LogRecord;
import academy.incidentradar.stats.Statistics;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StatisticsPrinterTest {

    @Test
    @DisplayName("Статистика печатается в переданный поток")
    void printsStatisticsToProvidedStream() {
        Statistics statistics = new Statistics();

        statistics.add(createRecord(200, "/index.html", 100));
        statistics.add(createRecord(200, "/index.html", 300));
        statistics.add(createRecord(404, "/missing.html", 200));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        StatisticsPrinter printer = new StatisticsPrinter(new PrintStream(output));

        printer.print(statistics);

        String expected = """
                Статистика запросов:
                Всего запросов: 3

                Количество ответов по HTTP-кодам:
                200: 2
                404: 1

                Топ-10 запрашиваемых ресурсов:
                /index.html: 2
                /missing.html: 1

                Размеры ответов:
                Средний размер: 200.00 байт
                Максимальный размер: 300 байт
                95-й перцентиль (p95): 300 байт
                """;

        assertEquals(expected.lines().toList(), output.toString().lines().toList());
    }

    private LogRecord createRecord(int statusCode, String resource, long responseSize) {
        return new LogRecord(
                "127.0.0.1",
                OffsetDateTime.parse("2025-01-01T12:00:00Z"),
                "GET",
                resource,
                "HTTP/1.1",
                statusCode,
                responseSize);
    }
}
