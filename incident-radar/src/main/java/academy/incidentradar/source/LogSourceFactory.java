package academy.incidentradar.source;

import java.io.IOException;
import java.nio.file.Path;

public class LogSourceFactory {

    public LogSource create(String inputPath, InputSourceType sourceType) throws IOException {
        return switch (sourceType) {
            case LOCAL_FILE -> new FileLogSource(Path.of(inputPath));
            case GLOB -> new GlobLogSource(Path.of(inputPath));
            case URL -> new UrlLogSource(inputPath);
        };
    }
}
