package academy.dealradar.cli;

import academy.dealradar.report.ReportFormat;
import java.nio.file.Path;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "deal-radar", mixinStandardHelpOptions = true)
public final class CliOptions {

    private static final Path DEFAULT_HISTORY_PATH = Path.of("price-history.json");

    @Option(names = "--config", required = true, paramLabel = "<file>")
    private @Nullable Path configPath;

    @ArgGroup(exclusive = true, multiplicity = "1")
    private @Nullable ProductSelection selection;

    @Option(names = "--report", paramLabel = "<file>")
    private @Nullable Path reportPath;

    @Option(names = "--format", paramLabel = "<format>", description = "Формат отчёта (json, md, html)")
    private ReportFormat format = ReportFormat.JSON;

    @Option(names = "--history", paramLabel = "<file>")
    private Path historyPath = DEFAULT_HISTORY_PATH;

    @Option(names = "--notify-file", paramLabel = "<file>")
    private @Nullable Path notifyFile;

    public Path configPath() {
        if (configPath == null) {
            throw new IllegalStateException("Не указан --config");
        }

        return configPath;
    }

    public String productId() {
        if (selection == null || selection.productId == null) {
            throw new IllegalStateException("Не указан --product");
        }

        return selection.productId;
    }

    public boolean all() {
        return selection != null && selection.all;
    }

    public Optional<Path> reportPath() {
        return Optional.ofNullable(reportPath);
    }

    public ReportFormat format() {
        return format;
    }

    public Path historyPath() {
        return historyPath;
    }

    public Optional<Path> notifyFile() {
        return Optional.ofNullable(notifyFile);
    }

    static final class ProductSelection {

        @Option(names = "--product", paramLabel = "<id>", description = "Проверить конкретный товар.")
        private @Nullable String productId;

        @Option(names = "--all", arity = "0", description = "Проверить все товары из конфигурации.")
        private boolean all;
    }
}
