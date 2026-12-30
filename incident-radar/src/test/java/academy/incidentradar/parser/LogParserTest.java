package academy.incidentradar.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LogParserTest {

    private final LogParser parser = new LogParser();

    @Test
    @DisplayName("Корректная високосная дата успешно парсится")
    void parsesFebruary29InLeapYear() {
        assertEquals(
                "2024-02-29T08:05:32Z",
                parser.parse(logWithDate("29/Feb/2024:08:05:32 +0000"))
                        .orElseThrow()
                        .timestamp()
                        .toString());
    }

    @Test
    @DisplayName("29 февраля невисокосного года отклоняется")
    void rejectsFebruary29InNonLeapYear() {
        assertTrue(parser.parse(logWithDate("29/Feb/2025:08:05:32 +0000")).isEmpty());
    }

    @Test
    @DisplayName("Несуществующие даты и время отклоняются")
    void rejectsInvalidDatesAndTime() {
        assertTrue(parser.parse(logWithDate("31/Feb/2025:08:05:32 +0000")).isEmpty());
        assertTrue(parser.parse(logWithDate("31/Apr/2025:08:05:32 +0000")).isEmpty());
        assertTrue(parser.parse(logWithDate("17/May/2015:24:00:00 +0000")).isEmpty());
    }

    @Test
    @DisplayName("Строка, обрезанная после размера ответа, отклоняется")
    void rejectsLineTruncatedAfterResponseSize() {
        assertTrue(parser.parse(logWithSuffix("1024")).isEmpty());
    }

    @Test
    @DisplayName("Строка, обрезанная после referer, отклоняется")
    void rejectsLineTruncatedAfterReferer() {
        assertTrue(parser.parse(logWithSuffix("1024 \"-\"")).isEmpty());
    }

    @Test
    @DisplayName("Дополнительное поле после user agent отклоняется")
    void rejectsExtraFieldAfterUserAgent() {
        assertTrue(
                parser.parse(logWithSuffix("1024 \"-\" \"test-agent\" extra")).isEmpty());
    }

    private String logWithDate(String date) {
        return "127.0.0.1 - - [" + date + "] " + "\"GET /index.html HTTP/1.1\" 200 1024 " + "\"-\" \"test-agent\"";
    }

    private String logWithSuffix(String suffix) {
        return "127.0.0.1 - - [17/May/2015:08:05:32 +0000] " + "\"GET /index.html HTTP/1.1\" 200 " + suffix;
    }
}
