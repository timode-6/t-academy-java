package academy.incidentradar.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.incidentradar.model.LogRecord;
import academy.incidentradar.stats.ResourceCount;
import academy.incidentradar.stats.Statistics;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: подсчёт статистики. */
@DisplayName("MR2. Статистика")
class StatisticsTest {

    @Test
    @DisplayName("Распределение кодов: 200,200,404,500,500,500 -> 200:2, 404:1, 500:3")
    void responseCodesAreCounted() {
        Statistics statistics = new Statistics();

        addRecord(statistics, "/a", 200, 100);
        addRecord(statistics, "/b", 200, 100);
        addRecord(statistics, "/c", 404, 100);
        addRecord(statistics, "/d", 500, 100);
        addRecord(statistics, "/e", 500, 100);
        addRecord(statistics, "/f", 500, 100);

        assertEquals(Map.of(200, 2L, 404, 1L, 500, 3L), statistics.getResponseCodes());
        assertEquals(
                List.of(200, 404, 500),
                statistics.getResponseCodes().keySet().stream().toList());
        assertEquals(6, statistics.getTotalRequests());
    }

    @Test
    @DisplayName("Top-10 ресурсов отсортирован по убыванию количества")
    void topResourcesAreSortedDescending() {
        Statistics statistics = new Statistics();

        String[] resources = {"/f", "/a", "/k", "/c", "/i", "/b", "/j", "/e", "/h", "/d", "/g"};

        for (int i = 0; i < resources.length; i++) {
            int count = resources[i].charAt(1) - 'a' + 1;

            for (int j = 0; j < count; j++) {
                addRecord(statistics, resources[i], 200, 100);
            }
        }

        assertEquals(
                List.of(
                        new ResourceCount("/k", 11),
                        new ResourceCount("/j", 10),
                        new ResourceCount("/i", 9),
                        new ResourceCount("/h", 8),
                        new ResourceCount("/g", 7),
                        new ResourceCount("/f", 6),
                        new ResourceCount("/e", 5),
                        new ResourceCount("/d", 4),
                        new ResourceCount("/c", 3),
                        new ResourceCount("/b", 2)),
                statistics.getTopResources());
    }

    @Test
    @DisplayName("Размеры 100..500: average 300, max 500, p95 500")
    void responseSizeStatistics() {
        Statistics statistics = new Statistics();

        addRecord(statistics, "/a", 200, 100);
        addRecord(statistics, "/b", 200, 200);
        addRecord(statistics, "/c", 200, 300);
        addRecord(statistics, "/d", 200, 400);
        addRecord(statistics, "/e", 200, 500);

        assertEquals(300.0, statistics.getAverageResponseSize().orElseThrow());
        assertEquals(500L, statistics.getMaxResponseSize().orElseThrow());
        assertEquals(500L, statistics.getP95ResponseSize().orElseThrow());
    }

    @Test
    @DisplayName("Дробные значения округляются до 2 знаков после запятой")
    void fractionalValuesAreRoundedToTwoDecimals() {
        Statistics statistics = new Statistics();

        addRecord(statistics, "/a", 200, 100);
        addRecord(statistics, "/b", 200, 102);
        addRecord(statistics, "/c", 200, 103);

        assertEquals(101.67, statistics.getAverageResponseSize().orElseThrow());
    }

    @Test
    @DisplayName("Выбранный метод расчёта p95 зафиксирован и воспроизводим")
    void p95MethodIsDocumentedAndStable() {
        Statistics statistics = new Statistics();

        for (int i = 1; i <= 20; i++) {
            addRecord(statistics, "/resource-" + i, 200, i * 100L);
        }

        assertEquals(1900L, statistics.getP95ResponseSize().orElseThrow());
    }

    private static void addRecord(Statistics statistics, String resource, int statusCode, long responseSize) {
        statistics.add(new LogRecord(
                "127.0.0.1",
                OffsetDateTime.parse("2015-05-17T08:05:32Z"),
                "GET",
                resource,
                "HTTP/1.1",
                statusCode,
                responseSize));
    }
}
