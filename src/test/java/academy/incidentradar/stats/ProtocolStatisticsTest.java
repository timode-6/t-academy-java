package academy.incidentradar.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.incidentradar.model.LogRecord;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Статистика протоколов")
class ProtocolStatisticsTest {

    @Test
    @DisplayName("Протоколы подсчитываются")
    void protocolsAreCounted() {
        Statistics statistics = new Statistics();

        addRecord(statistics, "/a", "HTTP/1.1", 200, 100);
        addRecord(statistics, "/b", "HTTP/1.1", 200, 100);
        addRecord(statistics, "/c", "HTTP/1.1", 404, 100);

        assertEquals(Map.of("HTTP/1.1", 3L), statistics.getProtocols());
    }

    @Test
    @DisplayName("Протоколы подсчитываются и отсортированы")
    void protocolsAreCountedAndSorted() {
        Statistics statistics = new Statistics();

        addRecord(statistics, "/a", "HTTP/2.0", 200, 100);
        addRecord(statistics, "/b", "HTTP/1.1", 200, 100);
        addRecord(statistics, "/c", "HTTP/2.0", 404, 100);
        addRecord(statistics, "/d", "HTTP/1.0", 200, 100);
        addRecord(statistics, "/e", "HTTP/3", 200, 100);

        assertEquals(
                Map.of(
                        "HTTP/1.0", 1L,
                        "HTTP/1.1", 1L,
                        "HTTP/2.0", 2L,
                        "HTTP/3", 1L),
                statistics.getProtocols());

        assertEquals(
                List.of("HTTP/1.0", "HTTP/1.1", "HTTP/2.0", "HTTP/3"),
                statistics.getProtocols().keySet().stream().toList());
    }

    private static void addRecord(
            Statistics statistics, String resource, String protocol, int statusCode, long responseSize) {
        statistics.add(new LogRecord(
                "127.0.0.1",
                OffsetDateTime.parse("2015-05-17T08:05:32Z"),
                "GET",
                resource,
                protocol,
                statusCode,
                responseSize));
    }
}
