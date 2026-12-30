package academy.incidentradar.mandatory.mr1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: валидация аргументов командной строки. */
@DisplayName("MR1. Валидация аргументов CLI")
class CliValidationTest {

    @Test
    @DisplayName("Не передан обязательный --path -> exit code 2")
    void missingPathExitsWithTwo() {
        var result = CliRunner.run();

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Missing required option: '--path"), result.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"xml", "csv", "txt"})
    @DisplayName("Неподдерживаемый --output-format \"{0}\" -> exit code 2")
    void unsupportedOutputFormatExitsWithTwo(String format, @TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("input.log"));

        var result = CliRunner.run("--path", input.toString(), "--output-format", format);

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Invalid value for option '--output-format'"), result.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025-03-01", "2025-03-02"})
    @DisplayName("--from больше или равен --to -> exit code 2")
    void fromNotBeforeToExitsWithTwo(String from, @TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("input.log"));

        var result = CliRunner.run("--path", input.toString(), "--from", from, "--to", "2025-03-01");

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(
                result.stderr().contains("Параметр --from должен указывать на дату раньше, чем --to"),
                result.toString());
    }

    @Test
    @DisplayName("Несуществующий локальный файл -> exit code 2")
    void missingLocalFileExitsWithTwo(@TempDir Path tempDir) {
        Path missingFile = tempDir.resolve("missing.log");

        var result = CliRunner.run("--path", missingFile.toString());

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Входной файл не существует"), result.toString());
    }

    @Test
    @DisplayName("Расширение файла отчёта не соответствует формату -> exit code 2")
    void outputExtensionMismatchExitsWithTwo(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("input.log"));

        var result = CliRunner.run(
                "--path", input.toString(),
                "--output-format", "markdown",
                "--output-path", tempDir.resolve("report.json").toString());

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Путь для сохранения должен иметь расширение .md"), result.toString());
    }
}
