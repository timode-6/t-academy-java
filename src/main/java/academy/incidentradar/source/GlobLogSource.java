package academy.incidentradar.source;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class GlobLogSource implements LogSource {
    private final Path pattern;

    public GlobLogSource(Path pattern) {
        this.pattern = Objects.requireNonNull(pattern);
    }

    @Override
    public void readLines(Consumer<String> consumer) throws IOException {
        Objects.requireNonNull(consumer);

        Path directory = pattern.getParent();
        if (directory == null) {
            directory = Path.of(".");
        }

        Path fileName = pattern.getFileName();
        if (fileName == null) {
            throw new InvalidInputException("Glob-маска должна содержать имя файла.");
        }

        List<Path> matchedFiles = new ArrayList<>();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, fileName.toString())) {
            for (Path file : files) {
                if (Files.isRegularFile(file)) {
                    matchedFiles.add(file);
                }
            }
        } catch (NoSuchFileException exception) {
            throw new InvalidInputException("Директория для glob-маски не существует: " + directory, exception);
        }

        if (matchedFiles.isEmpty()) {
            throw new InvalidInputException("Нет файлов, соответствующих glob-маске: " + pattern);
        }

        matchedFiles.sort(Comparator.naturalOrder());

        for (Path file : matchedFiles) {
            InputFileValidator.validateExtension(file);
        }

        for (Path file : matchedFiles) {
            new FileLogSource(file).readLines(consumer);
        }
    }
}
