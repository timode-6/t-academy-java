package academy.dealradar.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record ValidatedPaths(Path config, Path history, Optional<Path> report, Optional<Path> notifyFile) {

    public static ValidatedPaths from(CliOptions options) {

        try {
            Path config = options.configPath().toRealPath();

            if (!Files.isRegularFile(config)) {
                throw new IllegalArgumentException("Файл конфигурации не является обычным файлом: " + config);
            }

            Path history = resolveOutputPath(options.historyPath());

            Optional<Path> report = options.reportPath().map(ValidatedPaths::resolveOutputPath);

            Optional<Path> notifyFile = options.notifyFile().map(ValidatedPaths::resolveOutputPath);

            List<Path> paths = new ArrayList<>();

            paths.add(config);
            paths.add(history);
            report.ifPresent(paths::add);
            notifyFile.ifPresent(paths::add);

            validateNoCollisions(paths);

            return new ValidatedPaths(config, history, report, notifyFile);

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Не удалось проверить пути файлов: " + exception.getMessage(), exception);
        }
    }

    private static Path resolveOutputPath(Path requestedPath) {

        Path absolutePath = requestedPath.toAbsolutePath();

        Path fileName = absolutePath.getFileName();
        Path parent = absolutePath.getParent();

        if (fileName == null
                || parent == null
                || fileName.toString().equals(".")
                || fileName.toString().equals("..")) {

            throw new IllegalArgumentException("Некорректный путь выходного файла: " + requestedPath);
        }

        try {
            Files.createDirectories(parent);

            Path realParent = parent.toRealPath();

            Path candidate = realParent.resolve(fileName);

            if (Files.exists(candidate, LinkOption.NOFOLLOW_LINKS)) {
                candidate = candidate.toRealPath();
            }

            if (Files.exists(candidate) && !Files.isRegularFile(candidate)) {
                throw new IllegalArgumentException("Выходной путь не является обычным файлом: " + candidate);
            }

            return candidate;

        } catch (IOException exception) {
            throw new IllegalArgumentException("Не удалось разрешить выходной путь: " + requestedPath, exception);
        }
    }

    private static void validateNoCollisions(List<Path> paths) {

        for (int i = 0; i < paths.size(); i++) {

            for (int j = i + 1; j < paths.size(); j++) {

                Path first = paths.get(i);
                Path second = paths.get(j);

                try {
                    boolean samePath = first.equals(second);

                    boolean sameFile = Files.exists(first) && Files.exists(second) && Files.isSameFile(first, second);

                    if (samePath || sameFile) {
                        throw new IllegalArgumentException(
                                "Несколько параметров указывают на один файл: " + first + " и " + second);
                    }

                } catch (IOException exception) {
                    throw new IllegalArgumentException(
                            "Не удалось проверить совпадение путей: " + first + " и " + second, exception);
                }
            }
        }
    }
}
