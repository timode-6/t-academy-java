package academy.incidentradar.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.incidentradar.model.LogRecord;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StatisticsRoundingTest {

    @Test
    @DisplayName("Среднее 1.005 округляется до 1.01")
    void averageUsesPreciseDecimalRounding() {
        Statistics statistics = new Statistics();

        for (int i = 0; i < 199; i++) {
            addRecord(statistics, "/size-1", 1);
        }
        addRecord(statistics, "/size-2", 2);

        assertEquals(1.01, statistics.getAverageResponseSize().orElseThrow());
    }

    private static void addRecord(Statistics statistics, String resource, long responseSize) {
        statistics.add(new LogRecord(
                "127.0.0.1",
                OffsetDateTime.parse("2015-05-17T08:05:32Z"),
                "GET",
                resource,
                "HTTP/1.1",
                200,
                responseSize));
    }
}
