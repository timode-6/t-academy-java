package academy.incidentradar.source;

import java.nio.file.Path;

public class LogSourceFactory {

    private final InputSourceDetector detector = new InputSourceDetector();

    public LogSource create(String inputPath) throws InvalidInputException {
        return switch (detector.detect(inputPath)) {
            case LOCAL_FILE -> new FileLogSource(Path.of(inputPath));
            case GLOB -> new GlobLogSource(Path.of(inputPath));
            case URL -> new UrlLogSource(inputPath);
        };
    }
}
