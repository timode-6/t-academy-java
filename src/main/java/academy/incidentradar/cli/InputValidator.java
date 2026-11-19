package academy.incidentradar.cli;

import academy.incidentradar.report.OutputFormat;
import academy.incidentradar.source.InputFileValidator;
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

    public record ComparisonDates(
            @Nullable LocalDate from, @Nullable LocalDate to) {}

    public Optional<String> validate(
            String inputPath,
            InputSourceType sourceType,
            OutputFormat outputFormat,
            @Nullable Path outputPath,
            @Nullable LocalDate from,
            @Nullable LocalDate to,
            ComparisonDates comparisonDates) {

        if (from != null && to != null && !from.isBefore(to)) {
            return Optional.of("Параметр --from должен указывать на дату раньше, чем --to.");
        }

        if (comparisonDates.from() != null
                && comparisonDates.to() != null
                && !comparisonDates.from().isBefore(comparisonDates.to())) {
            return Optional.of("Параметр --compare-from должен указывать на дату раньше, чем --compare-to.");
        }

        Optional<String> outputPathError = validateOutputPath(outputFormat, outputPath);
        if (outputPathError.isPresent()) {
            return outputPathError;
        }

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

    private Optional<String> validateOutputPath(OutputFormat outputFormat, @Nullable Path outputPath) {
        if (outputPath == null) {
            return Optional.empty();
        }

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

        if (Files.exists(outputPath)) {
            return Optional.of("Файл отчета уже существует: " + outputPath);
        }

        Path parent = outputPath.toAbsolutePath().getParent();

        if (parent != null && !Files.isDirectory(parent)) {
            return Optional.of("Директория для сохранения отчета не существует: " + parent);
        }

        return Optional.empty();
    }
}
