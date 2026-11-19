package academy.incidentradar.cli;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AdocReportCliTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("AsciiDoc-отчёт создаётся и содержит заголовки и таблицы")
    void adocReportHasHeaderAndTables() throws IOException {
        Path output = tempDir.resolve("report.adoc");

        var result = CliRunner.run(
                "--path", "samples/logs/reference-codes.log",
                "--output-format", "adoc",
                "--output-path", output.toString());

        assertThat(result.exitCode()).isZero();
        assertThat(Files.exists(output)).isTrue();

        String report = Files.readString(output);

        assertThat(report)
                .contains("= Отчет Incident Radar")
                .contains("== Файлы")
                .contains("== Общая статистика")
                .contains("== Коды ответов")
                .contains("== Протоколы")
                .contains("== Запросы по дням недели")
                .contains("== Популярные ресурсы")
                .contains("== Размер ответов (байты)")
                .contains("| Всего запросов | 6")
                .contains("| 500 Internal Server Error | 3")
                .contains("| HTTP/1.1 | 6")
                .contains("| суббота | 6")
                .contains("| воскресенье | 0")
                .contains("|===");
    }

    @Test
    @DisplayName("AsciiDoc-формат отклоняет файл с неправильным расширением")
    void adocFormatRejectsWrongOutputExtension() {
        Path output = tempDir.resolve("report.md");

        var result = CliRunner.run(
                "--path", "samples/logs/reference-codes.log",
                "--output-format", "adoc",
                "--output-path", output.toString());

        assertThat(result.exitCode()).isEqualTo(2);
        assertThat(result.stderr()).contains("расширение .adoc");
        assertThat(Files.exists(output)).isFalse();
    }

    @Test
    @DisplayName("Сравнение периодов через CLI создаёт отчёт с правильными дельтами")
    void comparisonReportContainsCorrectDeltas() throws IOException {
        Path input = tempDir.resolve("comparison.log");
        Path output = tempDir.resolve("comparison.adoc");

        Files.writeString(input, """
            127.0.0.1 - - [01/Mar/2025:12:00:00 +0000] "GET /first HTTP/1.1" 200 100 "-" "test-agent"
            127.0.0.1 - - [01/Mar/2025:12:01:00 +0000] "GET /second HTTP/1.1" 200 200 "-" "test-agent"
            127.0.0.1 - - [02/Mar/2025:12:02:00 +0000] "GET /third HTTP/1.1" 404 300 "-" "test-agent"
            127.0.0.1 - - [04/Mar/2025:12:00:00 +0000] "GET /fourth HTTP/1.1" 500 400 "-" "test-agent"
            127.0.0.1 - - [05/Mar/2025:12:01:00 +0000] "GET /fifth HTTP/1.1" 200 500 "-" "test-agent"
            """);

        var result = CliRunner.run(
                "--path", input.toString(),
                "--output-format", "adoc",
                "--output-path", output.toString(),
                "--from", "2025-03-01",
                "--to", "2025-03-02",
                "--compare-from", "2025-03-04",
                "--compare-to", "2025-03-05");

        assertThat(result.exitCode())
                .withFailMessage("Результат запуска CLI:\n%s", result)
                .isZero();

        assertThat(Files.exists(output)).isTrue();

        String report = Files.readString(output);

        assertThat(report)
                .contains("== Сравнение периодов")
                .contains("| Всего запросов | 3 | 2 | -1 | -33.33%")
                .contains("| Средний размер ответа (байты) | 200.00 | 450.00 | +250.00 | +125.00%")
                .contains("| 200 OK | 2 | 1 | -1 | -50.00%")
                .contains("| 404 Not Found | 1 | 0 | -1 | -100.00%")
                .contains("| 500 Internal Server Error | 0 | 1 | +1 | N/A");
    }
}
