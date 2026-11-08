package academy.incidentradar;

import academy.incidentradar.filter.DateFilter;
import academy.incidentradar.parser.LogLineProcessor;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.stats.Statistics;
import java.io.IOException;
import java.util.Objects;

public class LogAnalyzer {

    private final LogLineProcessor lineProcessor;
    private final DateFilter dateFilter;

    public LogAnalyzer(LogLineProcessor lineProcessor, DateFilter dateFilter) {
        this.lineProcessor = Objects.requireNonNull(lineProcessor);
        this.dateFilter = Objects.requireNonNull(dateFilter);
    }

    public Statistics analyze(LogSource source) throws IOException {
        Objects.requireNonNull(source);

        Statistics statistics = new Statistics();

        source.readLines(line -> lineProcessor.process(line, record -> {
            if (dateFilter.test(record)) {
                statistics.add(record);
            }
        }));
        return statistics;
    }
}
