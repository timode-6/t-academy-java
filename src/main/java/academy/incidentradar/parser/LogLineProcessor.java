package academy.incidentradar.parser;

import academy.incidentradar.model.LogRecord;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogLineProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(LogLineProcessor.class);

    private final LogParser parser;

    public LogLineProcessor(LogParser parser) {
        this.parser = parser;
    }

    public boolean process(String line, Consumer<LogRecord> recordConsumer) {
        Optional<LogRecord> result = parser.parse(line);

        if (result.isEmpty()) {
            LOG.warn("skipped malformed log line");
            return false;
        }

        recordConsumer.accept(result.orElseThrow());
        return true;
    }
}
