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
}
