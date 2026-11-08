package academy.incidentradar.cli;

import academy.incidentradar.LogAnalyzer;
import academy.incidentradar.filter.DateFilter;
import academy.incidentradar.parser.LogLineProcessor;
import academy.incidentradar.parser.LogParser;
import academy.incidentradar.source.InputSourceDetector;
import academy.incidentradar.source.InputSourceType;
import academy.incidentradar.source.InvalidInputException;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.source.LogSourceFactory;
import academy.incidentradar.stats.Statistics;
import java.io.IOException;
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

    private final InputSourceDetector sourceDetector = new InputSourceDetector();

    @Option(
            names = {"-p", "--path"},
            required = true,
            description = "Путь к log файлу, glob-маске или URL")
    private @Nullable String path;

    @Option(
            names = {"-f", "--output-format"},
            description = "Формат вывода: json или markdown",
            converter = OutputFormatConverter.class)
    private OutputFormat outputFormat = OutputFormat.MARKDOWN;

    @Option(
            names = {"-o", "--output-path"},
            description = "Путь к отчету")
    private @Nullable String outputPath;

    @Option(names = "--from", description = "Start date (YYYY-MM-DD)", converter = LocalDateConverter.class)
    private @Nullable LocalDate from;

    @Option(names = "--to", description = "End date (YYYY-MM-DD)", converter = LocalDateConverter.class)
    private @Nullable LocalDate to;

    @Override
    public Integer call() {
        try {
            String inputPath = Objects.requireNonNull(path);

            Path parsedOutputPath = this.outputPath == null ? null : Path.of(this.outputPath);

            InputSourceType sourceType = sourceDetector.detect(inputPath);

            Optional<String> validationError =
                    inputValidator.validate(inputPath, sourceType, outputFormat, parsedOutputPath, from, to);
            if (validationError.isPresent()) {
                System.err.println(validationError.get());
                return INVALID_INPUT_EXIT_CODE;
            }

            LogSource source = logSourceFactory.create(inputPath, sourceType);

            LogAnalyzer analyzer = new LogAnalyzer(new LogLineProcessor(new LogParser()), new DateFilter(from, to));
            Statistics statistics = analyzer.analyze(source);

            System.out.println("Статистика запросов:");
            System.out.printf("Всего запросов: %d%n", statistics.getTotalRequests());

            System.out.println("\nКоличество ответов по HTTP-кодам:");
            statistics.getResponseCodes().forEach((code, count) -> System.out.printf("%d: %d%n", code, count));

            System.out.println("\nТоп-10 запрашиваемых ресурсов:");
            statistics
                    .getTopResources()
                    .forEach(
                            resource -> System.out.printf("%s — %d запросов%n", resource.resource(), resource.count()));

            System.out.println("\nРазмеры ответов:");
            System.out.printf(
                    "Средний размер: %.2f байт%n",
                    statistics.getAverageResponseSize().orElse(0.0));
            System.out.printf(
                    "Максимальный размер: %d байт%n",
                    statistics.getMaxResponseSize().orElse(0));
            System.out.printf(
                    "95-й перцентиль (p95): %d байт%n",
                    statistics.getP95ResponseSize().orElse(0));

            return 0;

        } catch (InvalidInputException exception) {
            System.err.println("Неверный ввод: " + exception.getMessage());
            return INVALID_INPUT_EXIT_CODE;
        } catch (IOException exception) {
            String message = exception.getMessage();

            if (message == null || message.isBlank()) {
                message = "I/O ошибка: " + exception.getClass().getSimpleName();
            }

            System.err.println("Не удалось прочитать лог: " + message);
            return UNEXPECTED_ERROR_EXIT_CODE;
        }
    }
}
