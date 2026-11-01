package academy.incidentradar.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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

        GlobLogSource source = new GlobLogSource(tempDir.resolve("*"));
        List<String> lines = new ArrayList<>();

        assertThrows(InvalidInputException.class, () -> source.readLines(lines::add));

        assertTrue(lines.isEmpty());
    }
}
