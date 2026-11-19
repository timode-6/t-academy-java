package academy.incidentradar.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CliArgumentsTest {

    @Test
    @DisplayName("Существующий файл -> exit code 0")
    void existingFileExitsWithZero(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("sample.log"));

        var result = CliRunner.run("--path", input.toString());

        assertEquals(0, result.exitCode(), result.toString());
    }

    @Test
    void malformedUrlExitsWithTwo() {
        CliRunner.Result result = CliRunner.run("--path", "http://host/a b.log");

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Некорректный URL: http://host/a b.log"), result.toString());
    }

    @Test
    void unsupportedInputExtensionExitsWithTwo(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("input.csv"));

        var result = CliRunner.run("--path", input.toString());

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Входной файл должен иметь расширение .log или .txt"), result.toString());
    }

    @Test
    void txtFileIsAccepted(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("input.txt"));

        var result = CliRunner.run("--path", input.toString());

        assertEquals(0, result.exitCode(), result.toString());
    }

    @Test
    void rootOutputPathExitsWithTwo(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("input.log"));

        var result = CliRunner.run("--path", input.toString(), "--output-path", "/");

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Путь для сохранения должен иметь расширение"), result.toString());
        assertFalse(result.stderr().contains("NullPointerException"), result.toString());
    }

    @Test
    void connectionRefusedExitsWithOneAndNoNullMessage() {
        CliRunner.Result result = CliRunner.run("--path", "http://127.0.0.1:1/a.log");

        assertEquals(1, result.exitCode(), result.toString());
        assertFalse(result.stderr().contains("null"), result.toString());
        assertTrue(result.stderr().contains("Не удалось получить лог по URL:"), result.toString());
    }

    @Test
    void equalComparisonDatesExitsWithTwo(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("sample.log"));

        var result = CliRunner.run(
                "--path", input.toString(),
                "--compare-from", "2025-03-01",
                "--compare-to", "2025-03-01");

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("--compare-from"), result.toString());
    }

    @Test
    void laterComparisonFromDateExitsWithTwo(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("sample.log"));

        var result = CliRunner.run(
                "--path", input.toString(),
                "--compare-from", "2025-03-02",
                "--compare-to", "2025-03-01");

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("--compare-from"), result.toString());
    }

    @Test
    void singleComparisonBoundaryIsAccepted(@TempDir Path tempDir) throws IOException {
        Path input = Files.createFile(tempDir.resolve("sample.log"));

        var result = CliRunner.run("--path", input.toString(), "--compare-from", "2025-03-01");

        assertEquals(0, result.exitCode(), result.toString());
    }
}
