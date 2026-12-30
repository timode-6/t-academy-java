package academy.incidentradar.cli;

import academy.incidentradar.LogAnalyzer;
import academy.incidentradar.filter.DateFilter;
import academy.incidentradar.parser.LogParser;
import academy.incidentradar.report.OutputFormat;
import academy.incidentradar.report.ReportWriter;
import academy.incidentradar.source.InputSourceDetector;
import academy.incidentradar.source.InputSourceType;
import academy.incidentradar.source.InvalidInputException;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.source.LogSourceFactory;
import academy.incidentradar.stats.Statistics;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "incident-radar")
public class CliArguments implements Callable<Integer> {
    private static final int INVALID_INPUT_EXIT_CODE = 2;
    private static final int UNEXPECTED_ERROR_EXIT_CODE = 1;

    private final LogSourceFactory logSourceFactory = new LogSourceFactory();

    private final InputValidator inputValidator = new InputValidator();

    private final ReportWriter reportWriter = new ReportWriter();

    private final InputSourceDetector sourceDetector = new InputSourceDetector();

    @Option(
            names = {"-p", "--path"},
            required = true,
            description = "Путь к log файлу, glob-маске или URL")
    private @Nullable String path;

    @Option(
            names = {"-f", "--output-format"},
            description = "Формат вывода: json, markdown или adoc",
            converter = OutputFormatConverter.class)
    private OutputFormat outputFormat = OutputFormat.MARKDOWN;

    @Option(
            names = {"-o", "--output-path"},
            description = "Путь к отчету")
    private @Nullable String outputPath;

    @Option(
            names = "--from",
            description = "Начальная дата основного периода (YYYY-MM-DD)",
            converter = LocalDateConverter.class)
    private @Nullable LocalDate from;

    @Option(
            names = "--to",
            description = "Конечная дата основного периода (YYYY-MM-DD)",
            converter = LocalDateConverter.class)
    private @Nullable LocalDate to;

    @Option(
            names = "--compare-from",
            description = "Начальная дата периода сравнения (YYYY-MM-DD)",
            converter = LocalDateConverter.class)
    private @Nullable LocalDate compareFrom;

    @Option(
            names = "--compare-to",
            description = "Конечная дата периода сравнения (YYYY-MM-DD)",
            converter = LocalDateConverter.class)
    private @Nullable LocalDate compareTo;

    @Override
    public Integer call() {
        try {
            String inputPath = Objects.requireNonNull(path);

            Path parsedOutputPath = this.outputPath == null ? null : Path.of(this.outputPath);

            InputSourceType sourceType = sourceDetector.detect(inputPath);

            Optional<String> validationError = inputValidator.validate(
                    inputPath,
                    sourceType,
                    outputFormat,
                    parsedOutputPath,
                    from,
                    to,
                    new InputValidator.ComparisonDates(compareFrom, compareTo));
            if (validationError.isPresent()) {
                System.err.println(validationError.get());
                return INVALID_INPUT_EXIT_CODE;
            }

            LogSource source = logSourceFactory.create(inputPath, sourceType);

            LogAnalyzer analyzer = new LogAnalyzer(new LogParser(), new DateFilter(from, to));

            if (compareFrom != null || compareTo != null) {
                LogAnalyzer.AnalysisResult result =
                        analyzer.analyzeWithComparison(source, new DateFilter(compareFrom, compareTo));

                reportWriter.write(result, source.getFiles(), outputFormat, parsedOutputPath);
            } else {
                Statistics statistics = analyzer.analyze(source);

                reportWriter.write(statistics, source.getFiles(), outputFormat, parsedOutputPath);
            }

            return 0;

        } catch (InvalidInputException exception) {
            System.err.println("Неверный ввод: " + exception.getMessage());
            return INVALID_INPUT_EXIT_CODE;
        } catch (FileAlreadyExistsException exception) {
            System.err.println("Файл отчета уже существует: " + exception.getFile());
            return INVALID_INPUT_EXIT_CODE;
        } catch (IOException exception) {
            String message = exception.getMessage();

            if (message == null || message.isBlank()) {
                message = exception.getClass().getSimpleName();
            }

            System.err.println("Ошибка ввода-вывода: " + message);
            return UNEXPECTED_ERROR_EXIT_CODE;
        }
    }
}
