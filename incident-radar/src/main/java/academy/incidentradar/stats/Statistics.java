package academy.incidentradar.stats;

import academy.incidentradar.model.LogRecord;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.TreeMap;

public class Statistics {

    private static final int TOP_RESOURCES_LIMIT = 10;
    private static final double P95_PERCENTILE = 0.95;

    private long totalRequests;

    private final Map<String, Long> protocols = new TreeMap<>();
    private final Map<DayOfWeek, Long> requestsByDayOfWeek = new TreeMap<>();
    private final Map<Integer, Long> responseCodes = new TreeMap<>();
    private final Map<String, Long> resourceCounts = new HashMap<>();

    private final Map<Long, Long> responseSizeCounts = new HashMap<>();
    private long totalResponseSize;
    private long maxResponseSize;

    public Statistics() {
        for (DayOfWeek day : EnumSet.allOf(DayOfWeek.class)) {
            requestsByDayOfWeek.put(day, 0L);
        }
    }

    public void add(LogRecord record) {
        totalRequests++;
        requestsByDayOfWeek.merge(record.timestamp().getDayOfWeek(), 1L, Long::sum);

        protocols.merge(record.protocol(), 1L, Long::sum);
        responseCodes.merge(record.statusCode(), 1L, Long::sum);
        resourceCounts.merge(record.resource(), 1L, Long::sum);

        long responseSize = record.responseSize();
        responseSizeCounts.merge(responseSize, 1L, Long::sum);
        totalResponseSize += responseSize;
        maxResponseSize = Math.max(maxResponseSize, responseSize);
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public Map<DayOfWeek, Long> getRequestsByDayOfWeek() {
        return Collections.unmodifiableMap(requestsByDayOfWeek);
    }

    public Map<Integer, Long> getResponseCodes() {
        return Collections.unmodifiableMap(responseCodes);
    }

    public Map<String, Long> getProtocols() {
        return Collections.unmodifiableMap(protocols);
    }

    public List<ResourceCount> getTopResources() {
        return resourceCounts.entrySet().stream()
                .map(entry -> new ResourceCount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(ResourceCount::count)
                        .reversed()
                        .thenComparing(ResourceCount::resource))
                .limit(TOP_RESOURCES_LIMIT)
                .toList();
    }

    public OptionalDouble getAverageResponseSize() {
        if (totalRequests == 0) {
            return OptionalDouble.empty();
        }

        BigDecimal average = BigDecimal.valueOf(totalResponseSize)
                .divide(BigDecimal.valueOf(totalRequests), 2, RoundingMode.HALF_UP);

        return OptionalDouble.of(average.doubleValue());
    }

    public OptionalLong getMaxResponseSize() {
        if (totalRequests == 0) {
            return OptionalLong.empty();
        }

        return OptionalLong.of(maxResponseSize);
    }

    public OptionalLong getP95ResponseSize() {
        if (totalRequests == 0) {
            return OptionalLong.empty();
        }

        List<Map.Entry<Long, Long>> sortedSizes = responseSizeCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();

        long targetRank = (long) Math.ceil(P95_PERCENTILE * totalRequests);
        long cumulativeCount = 0;

        for (Map.Entry<Long, Long> entry : sortedSizes) {
            cumulativeCount += entry.getValue();

            if (cumulativeCount >= targetRank) {
                return OptionalLong.of(entry.getKey());
            }
        }

        throw new IllegalStateException("Не удалось рассчитать 95-й перцентиль размера ответа");
    }
}
