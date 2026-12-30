package academy.incidentradar.model;

import java.time.OffsetDateTime;

public record LogRecord(
        String ip,
        OffsetDateTime timestamp,
        String method,
        String resource,
        String protocol,
        int statusCode,
        long responseSize) {}
