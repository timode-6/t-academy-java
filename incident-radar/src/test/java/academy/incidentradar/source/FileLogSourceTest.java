package academy.incidentradar.source;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileLogSourceTest {

    @Test
    void missingFileThrowsInvalidInputException(@TempDir Path tempDir) {
        Path missingFile = tempDir.resolve("missing.log");
        FileLogSource source = new FileLogSource(missingFile);

        InvalidInputException exception = assertThrows(InvalidInputException.class, () -> source.readLines(line -> {}));

        assertTrue(exception.getMessage().contains("Входной файл не существует"), exception.getMessage());
    }

    @Test
    void unreadableFileThrowsIOException(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("unreadable.log");
        Files.writeString(file, "some log line");

        Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(file);

        try {
            Files.setPosixFilePermissions(file, Set.of());

            boolean unreadable = !Files.isReadable(file);
            assumeTrue(unreadable, "Текущий пользователь все еще может прочитать файл");

            FileLogSource source = new FileLogSource(file);

            IOException exception = assertThrows(IOException.class, () -> source.readLines(line -> {}));

            assertTrue(!(exception instanceof InvalidInputException), exception.toString());
        } finally {
            Files.setPosixFilePermissions(file, permissions);
        }
    }
}
