package academy.incidentradar.filter;

import academy.incidentradar.model.LogRecord;
import java.time.LocalDate;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public class DateFilter {

    private final @Nullable LocalDate from;
    private final @Nullable LocalDate to;

    public DateFilter(@Nullable LocalDate from, @Nullable LocalDate to) {
        this.from = from;
        this.to = to;
    }

    public boolean test(LogRecord record) {
        Objects.requireNonNull(record);

        LocalDate date = record.timestamp().toLocalDate();

        return (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
    }
}
