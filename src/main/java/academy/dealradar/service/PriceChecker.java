package academy.dealradar.service;

import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.config.ProviderConfig;
import academy.dealradar.domain.CheckResult;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import academy.dealradar.provider.ProviderAAdapter;
import academy.dealradar.provider.ProviderAdapter;
import academy.dealradar.provider.ProviderBAdapter;
import academy.dealradar.provider.ProviderCAdapter;
import academy.dealradar.provider.ProviderClient;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.jspecify.annotations.Nullable;

public final class PriceChecker {

    private static final int SUCCESS_STATUS_CODE = 200;
    private static final int FIRST_NON_SUCCESS_STATUS_CODE = 300;

    private static final String PROVIDER_A_ID = "provider-a";
    private static final String PROVIDER_B_ID = "provider-b";
    private static final String PROVIDER_C_ID = "provider-c";

    private static final int TOO_MANY_REQUESTS_STATUS_CODE = 429;
    private static final int FIRST_SERVER_ERROR_STATUS_CODE = 500;
    private static final int LAST_SERVER_ERROR_STATUS_CODE = 599;

    private static final int MIN_HTTP_STATUS_CODE = 100;
    private static final int MAX_HTTP_STATUS_CODE = 599;

    private static final Map<String, ProviderAdapter> ADAPTERS = Map.of(
            PROVIDER_A_ID, new ProviderAAdapter(),
            PROVIDER_B_ID, new ProviderBAdapter(),
            PROVIDER_C_ID, new ProviderCAdapter());

    private final ProviderClient providerClient;
    private final OfferSelector offerSelector;

    public PriceChecker() {
        this.providerClient = new ProviderClient();
        this.offerSelector = new OfferSelector();
    }

    public CheckResult check(AppConfig config, ProductConfig product) throws InterruptedException {

        List<Future<ProviderOutcome>> futures = new ArrayList<>();
        Duration timeout = Duration.ofMillis(config.timeoutMs());

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            try {
                for (ProviderConfig provider : config.providers()) {
                    futures.add(
                            executor.submit(() -> checkProvider(provider, product.id(), timeout, config.retryCount())));
                }

                List<Offer> offers = new ArrayList<>();
                List<ProviderError> errors = new ArrayList<>();
                List<String> successfulProviders = new ArrayList<>();

                for (Future<ProviderOutcome> future : futures) {
                    ProviderOutcome outcome = getOutcome(future);

                    offers.addAll(outcome.offers());
                    outcome.error().ifPresent(errors::add);

                    if (outcome.successful()) {
                        successfulProviders.add(outcome.providerId());
                    }
                }

                return new CheckResult(
                        offers, errors, offerSelector.selectBest(offers, config.currency()), successfulProviders);

            } catch (InterruptedException exception) {
                futures.forEach(future -> future.cancel(true));
                throw exception;
            }
        }
    }

    private ProviderOutcome checkProvider(ProviderConfig provider, String productId, Duration timeout, int retryCount)
            throws InterruptedException {

        ProviderAdapter adapter = ADAPTERS.get(provider.id());

        if (adapter == null) {
            return failure(provider, "Не найден адаптер провайдера", null);
        }

        HttpResponse<String> response;

        try {
            response = getWithRetry(provider, productId, timeout, retryCount);

        } catch (IOException | IllegalArgumentException exception) {
            return failure(provider, errorReason(exception), null);
        }

        int statusCode = response.statusCode();

        if (!isValidHttpStatus(statusCode)) {
            return failure(provider, "Провайдер вернул некорректный HTTP-статус: " + statusCode, null);
        }

        if (statusCode < SUCCESS_STATUS_CODE || statusCode >= FIRST_NON_SUCCESS_STATUS_CODE) {
            return failure(provider, "HTTP " + statusCode, statusCode);
        }
        try {
            List<Offer> offers = adapter.parse(response.body(), productId, provider.id());

            return new ProviderOutcome(provider.id(), offers, Optional.empty(), true);

        } catch (IllegalArgumentException exception) {
            return failure(provider, errorReason(exception), statusCode);
        }
    }

    private HttpResponse<String> getWithRetry(
            ProviderConfig provider, String productId, Duration timeout, int retryCount)
            throws IOException, InterruptedException {

        int retriesRemaining = retryCount;

        while (true) {
            HttpResponse<String> response = providerClient.get(provider, productId, timeout);

            if (!isRetryableStatus(response.statusCode()) || retriesRemaining == 0) {
                return response;
            }

            retriesRemaining--;
        }
    }

    private static ProviderOutcome failure(ProviderConfig provider, String reason, @Nullable Integer statusCode) {

        return new ProviderOutcome(
                provider.id(), List.of(), Optional.of(new ProviderError(provider.id(), reason, statusCode)), false);
    }

    private static ProviderOutcome getOutcome(Future<ProviderOutcome> future) throws InterruptedException {

        try {
            return future.get();

        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();

            if (cause instanceof InterruptedException interrupted) {
                throw interrupted;
            }

            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }

            throw new IllegalStateException("Неожиданная ошибка выполнения задачи провайдера", cause);
        }
    }

    private static String errorReason(Exception exception) {
        String message = exception.getMessage();

        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message;
    }

    private static boolean isValidHttpStatus(int statusCode) {
        return statusCode >= MIN_HTTP_STATUS_CODE && statusCode <= MAX_HTTP_STATUS_CODE;
    }

    private static boolean isRetryableStatus(int statusCode) {
        return statusCode == TOO_MANY_REQUESTS_STATUS_CODE
                || (statusCode >= FIRST_SERVER_ERROR_STATUS_CODE && statusCode <= LAST_SERVER_ERROR_STATUS_CODE);
    }

    private record ProviderOutcome(
            String providerId, List<Offer> offers, Optional<ProviderError> error, boolean successful) {

        private ProviderOutcome {
            offers = List.copyOf(offers);
        }
    }
}
