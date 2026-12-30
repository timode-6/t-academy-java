package academy.incidentradar.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.incidentradar.model.LogRecord;
import java.time.DayOfWeek;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Статистика по дням недели")
class WeekdayStatisticsTest {

    @Test
    @DisplayName("Пустая статистика содержит все дни недели с нулевыми значениями")
    void emptyStatisticsContainsAllDays() {
        Statistics statistics = new Statistics();

        assertEquals(
                Map.of(
                        DayOfWeek.MONDAY, 0L,
                        DayOfWeek.TUESDAY, 0L,
                        DayOfWeek.WEDNESDAY, 0L,
                        DayOfWeek.THURSDAY, 0L,
                        DayOfWeek.FRIDAY, 0L,
                        DayOfWeek.SATURDAY, 0L,
                        DayOfWeek.SUNDAY, 0L),
                statistics.getRequestsByDayOfWeek());

        assertEquals(
                List.of(
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY,
                        DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY,
                        DayOfWeek.FRIDAY,
                        DayOfWeek.SATURDAY,
                        DayOfWeek.SUNDAY),
                statistics.getRequestsByDayOfWeek().keySet().stream().toList());
    }

    @Test
    @DisplayName("Запросы подсчитываются по всем дням недели")
    void requestsAreCountedByDayOfWeek() {
        Statistics statistics = new Statistics();

        addRecord(statistics, "2025-03-03T10:00:00Z");
        addRecord(statistics, "2025-03-04T10:00:00Z");
        addRecord(statistics, "2025-03-05T10:00:00Z");
        addRecord(statistics, "2025-03-06T10:00:00Z");
        addRecord(statistics, "2025-03-07T10:00:00Z");
        addRecord(statistics, "2025-03-08T10:00:00Z");
        addRecord(statistics, "2025-03-09T10:00:00Z");
        addRecord(statistics, "2025-03-09T11:00:00Z");

        assertEquals(
                Map.of(
                        DayOfWeek.MONDAY, 1L,
                        DayOfWeek.TUESDAY, 1L,
                        DayOfWeek.WEDNESDAY, 1L,
                        DayOfWeek.THURSDAY, 1L,
                        DayOfWeek.FRIDAY, 1L,
                        DayOfWeek.SATURDAY, 1L,
                        DayOfWeek.SUNDAY, 2L),
                statistics.getRequestsByDayOfWeek());
    }

    @Test
    @DisplayName("День недели определяется с учетом исходного часового пояса")
    void dayOfWeekUsesOriginalOffset() {
        Statistics statistics = new Statistics();

        addRecord(statistics, "2025-03-02T23:30:00-03:00");

        assertEquals(1L, statistics.getRequestsByDayOfWeek().get(DayOfWeek.SUNDAY));
        assertEquals(0L, statistics.getRequestsByDayOfWeek().get(DayOfWeek.MONDAY));
    }

    private static void addRecord(Statistics statistics, String timestamp) {
        statistics.add(
                new LogRecord("127.0.0.1", OffsetDateTime.parse(timestamp), "GET", "/test", "HTTP/1.1", 200, 100));
    }
}
