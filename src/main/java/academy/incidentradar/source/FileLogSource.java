package academy.incidentradar.source;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class FileLogSource implements LogSource {

    private final Path path;

    public FileLogSource(Path path) {
        this.path = Objects.requireNonNull(path);
    }

    @Override
    public void readLines(Consumer<String> consumer) throws IOException {
        Objects.requireNonNull(consumer);

        try (var lines = Files.lines(path)) {
            lines.forEach(consumer);
        } catch (NoSuchFileException exception) {
            throw new InvalidInputException("Входной файл не существует: " + path, exception);
        } catch (IOException exception) {
            throw new IOException(
                    "Не удалось прочитать входной файл: " + path
                            + ". Причина: " + exception.getClass().getSimpleName()
                            + (exception.getMessage() == null ? "" : " - " + exception.getMessage()),
                    exception);
        } catch (UncheckedIOException exception) {
            throw new IOException("Не удалось прочитать входной файл: " + path, exception.getCause());
        }
    }

    @Override
    public List<String> getFiles() {
        return List.of(path.toString());
    }
}
