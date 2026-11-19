package academy.incidentradar.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.report.OutputFormat;
import academy.incidentradar.source.InputSourceType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InputValidatorTest {

    private final InputValidator validator = new InputValidator();

    @TempDir
    Path tempDir;

    @Test
    void equalDatesAreRejected() {
        LocalDate date = LocalDate.of(2025, 1, 1);

        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                date,
                date,
                new InputValidator.ComparisonDates(null, null));

        assertTrue(result.isPresent());
        assertEquals("Параметр --from должен указывать на дату раньше, чем --to.", result.get());
    }

    @Test
    void earlierFromDateIsAccepted() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 2),
                new InputValidator.ComparisonDates(null, null));

        assertTrue(result.isEmpty());
    }

    @Test
    void laterFromDateIsRejected() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                LocalDate.of(2025, 1, 2),
                LocalDate.of(2025, 1, 1),
                new InputValidator.ComparisonDates(null, null));

        assertEquals("Параметр --from должен указывать на дату раньше, чем --to.", result.orElseThrow());
    }

    @Test
    void markdownOutputAcceptsMdExtension() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                Path.of("report.md"),
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertTrue(result.isEmpty());
    }

    @Test
    void jsonOutputAcceptsJsonExtension() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.JSON,
                Path.of("report.json"),
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertTrue(result.isEmpty());
    }

    @Test
    void markdownOutputRejectsJsonExtension() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                Path.of("report.json"),
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertEquals("Путь для сохранения должен иметь расширение .md для формата MARKDOWN.", result.orElseThrow());
    }

    @Test
    void unsupportedInputExtensionIsRejected() throws IOException {
        Path inputFile = tempDir.resolve("access.csv");
        Files.createFile(inputFile);

        var result = validator.validate(
                inputFile.toString(),
                InputSourceType.LOCAL_FILE,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertEquals("Входной файл должен иметь расширение .log или .txt: " + inputFile, result.orElseThrow());
    }

    @Test
    void existingLogFileIsAccepted() throws IOException {
        Path logFile = tempDir.resolve("access.log");
        Files.createFile(logFile);

        var result = validator.validate(
                logFile.toString(),
                InputSourceType.LOCAL_FILE,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertTrue(result.isEmpty());
    }

    @Test
    void missingInputFileIsRejected() {
        Path missingFile = tempDir.resolve("missing.log");

        var result = validator.validate(
                missingFile.toString(),
                InputSourceType.LOCAL_FILE,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertEquals("Входной файл не существует: " + missingFile, result.orElseThrow());
    }

    @Test
    void existingTxtFileIsAccepted() throws IOException {
        Path logFile = tempDir.resolve("access.txt");
        Files.createFile(logFile);

        var result = validator.validate(
                logFile.toString(),
                InputSourceType.LOCAL_FILE,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertTrue(result.isEmpty());
    }

    @Test
    void rootOutputPathIsRejected() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.LOCAL_FILE,
                OutputFormat.MARKDOWN,
                Path.of("/"),
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertEquals("Путь для сохранения должен иметь расширение .md для формата MARKDOWN.", result.orElseThrow());
    }

    @Test
    void existingOutputFileIsRejected() throws IOException {
        Path outputFile = tempDir.resolve("report.md");
        Files.createFile(outputFile);

        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                outputFile,
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertEquals("Файл отчета уже существует: " + outputFile, result.orElseThrow());
    }

    @Test
    void missingOutputDirectoryIsRejected() {
        Path outputFile = tempDir.resolve("missing-directory").resolve("report.md");

        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                outputFile,
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertEquals(
                "Директория для сохранения отчета не существует: "
                        + outputFile.toAbsolutePath().getParent(),
                result.orElseThrow());
    }

    @Test
    void outputPathIsValidatedBeforeInputFile() {
        Path missingInputFile = tempDir.resolve("missing.log");
        Path invalidOutputFile = tempDir.resolve("missing-directory").resolve("report.md");

        var result = validator.validate(
                missingInputFile.toString(),
                InputSourceType.LOCAL_FILE,
                OutputFormat.MARKDOWN,
                invalidOutputFile,
                null,
                null,
                new InputValidator.ComparisonDates(null, null));

        assertEquals(
                "Директория для сохранения отчета не существует: "
                        + invalidOutputFile.toAbsolutePath().getParent(),
                result.orElseThrow());
    }

    @Test
    void comparisonFromOnlyIsAccepted() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(LocalDate.of(2025, 1, 1), null));

        assertTrue(result.isEmpty());
    }

    @Test
    void comparisonToOnlyIsAccepted() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(null, LocalDate.of(2025, 1, 2)));

        assertTrue(result.isEmpty());
    }

    @Test
    void comparisonEqualDatesAreRejected() {
        LocalDate date = LocalDate.of(2025, 1, 1);

        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(date, date));

        assertEquals(
                "Параметр --compare-from должен указывать на дату раньше, чем --compare-to.", result.orElseThrow());
    }

    @Test
    void comparisonLaterFromDateIsRejected() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(LocalDate.of(2025, 1, 2), LocalDate.of(2025, 1, 1)));

        assertEquals(
                "Параметр --compare-from должен указывать на дату раньше, чем --compare-to.", result.orElseThrow());
    }

    @Test
    void comparisonEarlierFromDateIsAccepted() {
        var result = validator.validate(
                "https://example.com",
                InputSourceType.URL,
                OutputFormat.MARKDOWN,
                null,
                null,
                null,
                new InputValidator.ComparisonDates(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 2)));

        assertTrue(result.isEmpty());
    }
}
