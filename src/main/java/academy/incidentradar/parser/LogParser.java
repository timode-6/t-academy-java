package academy.incidentradar.parser;

import academy.incidentradar.model.LogRecord;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {

    private static final int METHOD_INDEX = 0;
    private static final int RESOURCE_INDEX = 1;
    private static final int PROTOCOL_INDEX = 2;

    private static final int REQUEST_PARTS_COUNT = 3;

    private static final int IP_GROUP = 1;

    private static final int STATUS_CODE_GROUP = 4;
    private static final int RESPONSE_SIZE_GROUP = 5;

    private static final int TIMESTAMP_GROUP = 2;
    private static final int REQUEST_GROUP = 3;

    private static final Pattern LOG_PATTERN =
            Pattern.compile("^(\\S+) \\S+ \\S+ \\[([^\\]]+)] \"([^\"]*)\" (\\d{3}) (\\d+) \"[^\"]*\" \"[^\"]*\"$");

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(
                    "dd/MMM/uuuu:HH:mm:ss Z", Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT);

    public Optional<LogRecord> parse(String line) {
        Objects.requireNonNull(line);

        Matcher matcher = LOG_PATTERN.matcher(line);

        if (!matcher.matches()) {
            return Optional.empty();
        }

        String[] requestParts = matcher.group(REQUEST_GROUP).trim().split("\\s+");

        if (requestParts.length != REQUEST_PARTS_COUNT) {
            return Optional.empty();
        }

        try {
            OffsetDateTime timestamp = OffsetDateTime.parse(matcher.group(TIMESTAMP_GROUP), DATE_FORMATTER);

            int statusCode = Integer.parseInt(matcher.group(STATUS_CODE_GROUP));
            long responseSize = Long.parseLong(matcher.group(RESPONSE_SIZE_GROUP));

            return Optional.of(new LogRecord(
                    matcher.group(IP_GROUP),
                    timestamp,
                    requestParts[METHOD_INDEX],
                    requestParts[RESOURCE_INDEX],
                    requestParts[PROTOCOL_INDEX],
                    statusCode,
                    responseSize));
        } catch (DateTimeParseException | NumberFormatException exception) {
            return Optional.empty();
        }
    }
}
