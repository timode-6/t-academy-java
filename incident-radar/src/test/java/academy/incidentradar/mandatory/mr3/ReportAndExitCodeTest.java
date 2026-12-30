package academy.incidentradar.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.support.CliRunner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: отчёты и коды возврата — blackbox-проверки CLI. */
@DisplayName("MR3. Отчёты и коды возврата")
class ReportAndExitCodeTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("JSON-отчёт валиден и содержит все обязательные поля")
    void jsonReportIsValidAndComplete() throws IOException {
        var result = CliRunner.run(
                "--path", "samples/logs/reference-codes.log",
                "--output-format", "json");

        assertThat(result.exitCode()).isZero();

        var json = new ObjectMapper().readTree(result.stdout());

        assertThat(json.has("files")).isTrue();
        assertThat(json.has("totalRequestsCount")).isTrue();
        assertThat(json.has("responseCodes")).isTrue();
        assertThat(json.has("resources")).isTrue();
        assertThat(json.has("responseSizeInBytes")).isTrue();
        assertThat(json.get("totalRequestsCount").asLong()).isEqualTo(6);
        assertThat(json.has("protocols")).isTrue();

        JsonNode files = json.get("files");
        assertThat(files.isArray()).isTrue();
        assertThat(files).isNotEmpty();

        JsonNode responseCodes = json.get("responseCodes");
        assertThat(responseCodes.get("200").asLong()).isEqualTo(2);
        assertThat(responseCodes.get("404").asLong()).isEqualTo(1);
        assertThat(responseCodes.get("500").asLong()).isEqualTo(3);

        JsonNode protocols = json.get("protocols");
        assertThat(protocols.get("HTTP/1.1").asLong()).isEqualTo(6);

        JsonNode weekdays = json.get("requestsByDayOfWeek");

        assertThat(weekdays.size()).isEqualTo(7);
        assertThat(weekdays.get("SATURDAY").asLong()).isEqualTo(6);
        assertThat(weekdays.get("SUNDAY").asLong()).isZero();
        JsonNode resources = json.get("resources");
        assertThat(resources).hasSize(1);
        assertThat(resources.get(0).get("resource").asText()).isEqualTo("/api/v1/accounts");
        assertThat(resources.get(0).get("count").asLong()).isEqualTo(6);

        JsonNode responseSize = json.get("responseSizeInBytes");
        assertThat(responseSize.get("average").asDouble()).isEqualTo(3092.67);
        assertThat(responseSize.get("max").asLong()).isEqualTo(5129);
        assertThat(responseSize.get("p95").asLong()).isEqualTo(5129);
    }

    @Test
    @DisplayName("Markdown-отчёт содержит заголовок и таблицы")
    void markdownReportHasHeaderAndTables() {
        var result = CliRunner.run(
                "--path", "samples/logs/reference-codes.log",
                "--output-format", "markdown");

        assertThat(result.exitCode()).isZero();

        assertThat(result.stdout())
                .contains("# Отчет Incident Radar")
                .contains("## Файлы")
                .contains("## Общая статистика")
                .contains("## Коды ответов")
                .contains("## Популярные ресурсы")
                .contains("## Размер ответов (байты)")
                .contains("| Метрика | Значение |")
                .contains("| Код | Количество |")
                .contains("| Ресурс | Количество |")
                .contains("|---|---:|")
                .contains("| Всего запросов | 6 |")
                .contains("| 500 Internal Server Error | 3 |")
                .contains("## Протоколы")
                .contains("| Протокол | Количество |")
                .contains("| HTTP/1.1 | 6 |")
                .contains("## Запросы по дням недели")
                .contains("| День недели | Количество |")
                .contains("| суббота | 6 |")
                .contains("| воскресенье | 0 |");
    }

    @Test
    @DisplayName("Существующий файл отчёта не перезаписывается -> ошибка")
    void existingOutputFileIsNotOverwritten() throws IOException {
        Path output = tempDir.resolve("report.json");
        Files.writeString(output, "НЕ ТРОГАТЬ");

        var result = CliRunner.run(
                "--path", "samples/logs/reference-codes.log",
                "--output-format", "json",
                "--output-path", output.toString());

        assertThat(result.exitCode()).isEqualTo(2);
        assertThat(result.stderr()).contains("уже существует");
        assertThat(Files.readString(output)).isEqualTo("НЕ ТРОГАТЬ");
    }

    @Test
    @DisplayName("Успешный запуск -> exit code 0")
    void successfulRunExitsWithZero() throws IOException {
        Path output = tempDir.resolve("successful-report.json");

        var result = CliRunner.run(
                "--path", "samples/logs/reference-codes.log",
                "--output-format", "json",
                "--output-path", output.toString());

        assertThat(result.exitCode()).isZero();
        assertThat(Files.exists(output)).isTrue();

        JsonNode json = new ObjectMapper().readTree(Files.readString(output));
        assertThat(json.get("totalRequestsCount").asLong()).isEqualTo(6);
    }

    @Test
    @DisplayName("Некорректное использование -> exit code 2, а не 1")
    void misuseExitsWithTwoNotOne() {
        Path output = tempDir.resolve("missing/report.json");

        var result = CliRunner.run(
                "--path", "samples/logs/reference-codes.log",
                "--output-format", "json",
                "--output-path", output.toString());

        assertThat(result.exitCode()).isEqualTo(2);
        assertThat(result.stderr()).contains("Директория для сохранения отчета не существует");
    }
}
