package academy.dealradar.domain;

import org.jspecify.annotations.Nullable;

public record ProviderError(
        String providerId, String reason, @Nullable Integer statusCode) {

    private static final int MIN_HTTP_STATUS_CODE = 100;
    private static final int MAX_HTTP_STATUS_CODE = 599;

    public ProviderError {
        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("ID провайдера не должен быть пустым");
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Причина ошибки не должна быть пустой");
        }

        if (statusCode != null && (statusCode < MIN_HTTP_STATUS_CODE || statusCode > MAX_HTTP_STATUS_CODE)) {
            throw new IllegalArgumentException("Некорректный HTTP-статус");
        }
    }
}
