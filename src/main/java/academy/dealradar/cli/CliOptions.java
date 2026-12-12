package academy.dealradar.cli;

import java.nio.file.Path;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "deal-radar", mixinStandardHelpOptions = true)
public final class CliOptions {

    @Option(names = "--config", required = true)
    private @Nullable Path configPath;

    @Option(names = "--product", required = true)
    private @Nullable String productId;

    public Path configPath() {
        if (configPath == null) {
            throw new IllegalStateException("Не указан --config");
        }
        return configPath;
    }

    public String productId() {
        if (productId == null) {
            throw new IllegalStateException("Не указан --product");
        }
        return productId;
    }
}
