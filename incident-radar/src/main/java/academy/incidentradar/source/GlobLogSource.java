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

    private final List<Path> matchedFiles;

    public GlobLogSource(Path pattern) throws IOException {
        this.pattern = Objects.requireNonNull(pattern);
        this.matchedFiles = resolveFiles();
    }

    @Override
    public void readLines(Consumer<String> consumer) throws IOException {
        Objects.requireNonNull(consumer);

        for (Path file : matchedFiles) {
            new FileLogSource(file).readLines(consumer);
        }
    }

    @Override
    public List<String> getFiles() {
        return matchedFiles.stream().map(Path::toString).toList();
    }

    private List<Path> resolveFiles() throws IOException {
        Path directory = pattern.getParent();
        if (directory == null) {
            directory = Path.of(".");
        }

        Path fileName = pattern.getFileName();
        if (fileName == null) {
            throw new InvalidInputException("Glob-маска должна содержать имя файла.");
        }

        List<Path> files = new ArrayList<>();

        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(directory, fileName.toString())) {
            for (Path file : directoryStream) {
                if (Files.isRegularFile(file)) {
                    files.add(file);
                }
            }
        } catch (NoSuchFileException exception) {
            throw new InvalidInputException("Директория для glob-маски не существует: " + directory, exception);
        }

        if (files.isEmpty()) {
            throw new InvalidInputException("Нет файлов, соответствующих glob-маске: " + pattern);
        }

        files.sort(Comparator.naturalOrder());

        for (Path file : files) {
            InputFileValidator.validateExtension(file);
        }

        return List.copyOf(files);
    }
}
