package academy.incidentradar;

import academy.incidentradar.filter.DateFilter;
import academy.incidentradar.model.LogRecord;
import academy.incidentradar.parser.LogParser;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.stats.Statistics;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogAnalyzer {

    private static final Logger LOG = LoggerFactory.getLogger(LogAnalyzer.class);

    private final LogParser parser;
    private final DateFilter dateFilter;

    public LogAnalyzer(LogParser parser, DateFilter dateFilter) {
        this.parser = Objects.requireNonNull(parser);
        this.dateFilter = Objects.requireNonNull(dateFilter);
    }

    public Statistics analyze(LogSource source) throws IOException {
        Objects.requireNonNull(source);

        Statistics statistics = new Statistics();
        readLines(source, statistics, Optional.empty());

        return statistics;
    }

    public AnalysisResult analyzeWithComparison(LogSource source, DateFilter comparisonDateFilter) throws IOException {
        Objects.requireNonNull(source);
        Objects.requireNonNull(comparisonDateFilter);

        Statistics mainStatistics = new Statistics();
        Statistics comparisonStatistics = new Statistics();

        ComparisonTarget comparisonTarget = new ComparisonTarget(comparisonDateFilter, comparisonStatistics);

        readLines(source, mainStatistics, Optional.of(comparisonTarget));

        return new AnalysisResult(mainStatistics, comparisonStatistics);
    }

    private void readLines(LogSource source, Statistics mainStatistics, Optional<ComparisonTarget> comparisonTarget)
            throws IOException {

        source.readLines(line -> {
            Optional<LogRecord> result = parser.parse(line);

            if (result.isEmpty()) {
                LOG.warn("skipped malformed log line");
                return;
            }

            LogRecord record = result.orElseThrow();

            if (dateFilter.test(record)) {
                mainStatistics.add(record);
            }

            comparisonTarget.ifPresent(target -> {
                if (target.dateFilter().test(record)) {
                    target.statistics().add(record);
                }
            });
        });
    }

    private record ComparisonTarget(DateFilter dateFilter, Statistics statistics) {}

    public record AnalysisResult(Statistics main, Statistics comparison) {}
}
