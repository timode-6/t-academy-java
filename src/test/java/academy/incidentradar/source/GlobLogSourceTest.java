package academy.incidentradar.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GlobLogSourceTest {

    @TempDir
    Path tempDir;

    @Test
    void globWithNoMatchesExitsWithTwo() {
        Path pattern = tempDir.resolve("missing-*.log");

        CliRunner.Result result = CliRunner.run("--path", pattern.toString());

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Нет файлов, соответствующих glob-маске"), result.toString());
    }

    @Test
    void globWithMissingDirectoryExitsWithTwo() {
        Path pattern = tempDir.resolve("missing-directory").resolve("*.log");

        CliRunner.Result result = CliRunner.run("--path", pattern.toString());

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Директория для glob-маски не существует"), result.toString());
    }

    @Test
    void globWithUnsupportedExtensionExitsWithTwo() throws IOException {
        Path file = tempDir.resolve("notes.md");
        Files.writeString(file, "This is not a log file.");

        Path pattern = tempDir.resolve("*");

        CliRunner.Result result = CliRunner.run("--path", pattern.toString());

        assertEquals(2, result.exitCode(), result.toString());
        assertTrue(result.stderr().contains("Входной файл должен иметь расширение .log или .txt"), result.toString());
    }

    @Test
    void unsupportedExtensionDoesNotReadAnyMatchedFiles() throws IOException {
        Path validFile = tempDir.resolve("a.log");
        Path invalidFile = tempDir.resolve("b.md");

        Files.writeString(validFile, "valid log line");
        Files.writeString(invalidFile, "invalid file");

        assertThrows(InvalidInputException.class, () -> new GlobLogSource(tempDir.resolve("*")));
    }

    @Test
    void getFilesReturnsMatchedFilesBeforeReading() throws IOException {
        Path secondFile = tempDir.resolve("b.log");
        Path firstFile = tempDir.resolve("a.log");

        Files.writeString(secondFile, "log content");
        Files.writeString(firstFile, "log content");

        GlobLogSource source = new GlobLogSource(tempDir.resolve("*.log"));

        assertEquals(2, source.getFiles().size());
        assertEquals(List.of(firstFile.toString(), secondFile.toString()), source.getFiles());
    }
}
