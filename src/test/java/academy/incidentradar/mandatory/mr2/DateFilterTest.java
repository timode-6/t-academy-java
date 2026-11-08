package academy.incidentradar.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.filter.DateFilter;
import academy.incidentradar.model.LogRecord;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: фильтрация по датам. */
@DisplayName("MR2. Фильтр по датам")
class DateFilterTest {

    private static final LogRecord RECORD_BEFORE = createRecord("2015-05-16T08:05:32Z");
    private static final LogRecord RECORD_FROM = createRecord("2015-05-17T08:05:32Z");
    private static final LogRecord RECORD_MIDDLE = createRecord("2015-05-18T08:05:32Z");
    private static final LogRecord RECORD_TO = createRecord("2015-05-19T08:05:32Z");
    private static final LogRecord RECORD_AFTER = createRecord("2015-05-20T08:05:32Z");
    private static final LogRecord RECORD_WITH_OFFSET = createRecord("2015-05-19T23:30:00-03:00");

    @Test
    @DisplayName("Без --from и --to обрабатываются все записи")
    void noFilterKeepsEverything() {
        DateFilter filter = new DateFilter(null, null);

        assertTrue(filter.test(RECORD_BEFORE));
        assertTrue(filter.test(RECORD_MIDDLE));
        assertTrue(filter.test(RECORD_AFTER));
    }

    @Test
    @DisplayName("Только --from: открытая правая граница")
    void onlyFromIsOpenEnded() {
        DateFilter filter = new DateFilter(LocalDate.parse("2015-05-17"), null);

        assertFalse(filter.test(RECORD_BEFORE));
        assertTrue(filter.test(RECORD_FROM));
        assertTrue(filter.test(RECORD_AFTER));
    }

    @Test
    @DisplayName("Только --to: открытая левая граница")
    void onlyToIsOpenEnded() {
        DateFilter filter = new DateFilter(null, LocalDate.parse("2015-05-19"));

        assertTrue(filter.test(RECORD_BEFORE));
        assertTrue(filter.test(RECORD_TO));
        assertFalse(filter.test(RECORD_AFTER));
    }

    @Test
    @DisplayName("Обе границы: период включительно")
    void bothBoundsAreInclusive() {
        DateFilter filter = new DateFilter(LocalDate.parse("2015-05-17"), LocalDate.parse("2015-05-19"));

        assertFalse(filter.test(RECORD_BEFORE));
        assertTrue(filter.test(RECORD_FROM));
        assertTrue(filter.test(RECORD_MIDDLE));
        assertTrue(filter.test(RECORD_TO));
        assertFalse(filter.test(RECORD_AFTER));
        assertTrue(filter.test(RECORD_WITH_OFFSET));
    }

    private static LogRecord createRecord(String timestamp) {
        return new LogRecord("127.0.0.1", OffsetDateTime.parse(timestamp), "GET", "/index.html", "HTTP/1.1", 200, 1024);
    }
}
