package academy.incidentradar.cli;

import academy.incidentradar.source.InputFileValidator;
import academy.incidentradar.source.InputSourceDetector;
import academy.incidentradar.source.InputSourceType;
import academy.incidentradar.source.InvalidInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

public class InputValidator {

    private final InputSourceDetector sourceDetector = new InputSourceDetector();

    public Optional<String> validate(
            String inputPath,
            OutputFormat outputFormat,
            @Nullable Path outputPath,
            @Nullable LocalDate from,
            @Nullable LocalDate to) {

        if (from != null && to != null && !from.isBefore(to)) {
            return Optional.of("Параметр --from должен указывать на дату раньше, чем --to.");
        }

        if (outputPath != null) {
            Path fileName = outputPath.getFileName();
            if (fileName == null) {
                return Optional.of("Путь для сохранения должен иметь расширение ." + outputFormat.extension()
                        + " для формата " + outputFormat + ".");
            }

            String actualFileName = fileName.toString().toLowerCase(Locale.ROOT);
            String expectedExtension = "." + outputFormat.extension();
            if (!actualFileName.endsWith(expectedExtension)) {
                return Optional.of("Путь для сохранения должен иметь расширение " + expectedExtension + " для формата "
                        + outputFormat + ".");
            }
        }

        InputSourceType sourceType = sourceDetector.detect(inputPath);
        if (sourceType == InputSourceType.LOCAL_FILE) {
            Path inputFile = Path.of(inputPath);
            if (!Files.isRegularFile(inputFile)) {
                return Optional.of("Входной файл не существует: " + inputPath);
            }

            try {
                InputFileValidator.validateExtension(inputFile);
            } catch (InvalidInputException exception) {
                return Optional.of(Objects.requireNonNullElse(
                        exception.getMessage(), "Входной файл имеет неподдерживаемое расширение."));
            }
        }

        return Optional.empty();
    }
}
