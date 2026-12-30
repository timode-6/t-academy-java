package academy.dealradar.service;

import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.config.ProviderConfig;
import academy.dealradar.domain.CheckResult;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import academy.dealradar.provider.ProviderAdapter;
import academy.dealradar.provider.ProviderAdapters;
import academy.dealradar.provider.ProviderClient;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PriceChecker {

    private static final Logger LOG = LoggerFactory.getLogger(PriceChecker.class);

    private static final int SUCCESS_STATUS_CODE = 200;
    private static final int FIRST_NON_SUCCESS_STATUS_CODE = 300;

    private static final int TOO_MANY_REQUESTS_STATUS_CODE = 429;
    private static final int FIRST_SERVER_ERROR_STATUS_CODE = 500;
    private static final int LAST_SERVER_ERROR_STATUS_CODE = 599;

    private static final int MIN_HTTP_STATUS_CODE = 100;
    private static final int MAX_HTTP_STATUS_CODE = 599;

    private static final long INITIAL_RETRY_DELAY_MS = 100L;
    private static final long MAX_RETRY_DELAY_MS = 2000L;

    private final Function<String, ProviderAdapter> adapterResolver;
    private final Sleeper sleeper;
    private final ProviderClient providerClient;
    private final OfferSelector offerSelector;

    public PriceChecker() {
        this(ProviderAdapters::require, Thread::sleep);
    }

    PriceChecker(Function<String, ProviderAdapter> adapterResolver, Sleeper sleeper) {
        this.adapterResolver = adapterResolver;
        this.sleeper = sleeper;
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

    @SuppressWarnings("checkstyle:IllegalCatch")
    private ProviderOutcome checkProvider(ProviderConfig provider, String productId, Duration timeout, int retryCount)
            throws InterruptedException {

        HttpResponse<String> response = null;
        try {
            ProviderAdapter adapter = adapterResolver.apply(provider.id());
            response = getWithRetry(provider, productId, timeout, retryCount);
            return parseResponse(provider, productId, adapter, response);
        } catch (IOException exception) {
            return failure(provider, errorReason(exception), null);
        } catch (RuntimeException exception) {
            LOG.error("Непредвиденная ошибка при проверке провайдера {}", provider.id(), exception);
            Integer statusCode = response == null ? null : response.statusCode();
            return failure(provider, errorReason(exception), statusCode);
        }
    }

    private static ProviderOutcome parseResponse(
            ProviderConfig provider, String productId, ProviderAdapter adapter, HttpResponse<String> response) {
        int statusCode = response.statusCode();

        if (!isValidHttpStatus(statusCode)) {
            return failure(provider, "Провайдер вернул некорректный HTTP-статус: " + statusCode, null);
        }

        if (statusCode < SUCCESS_STATUS_CODE || statusCode >= FIRST_NON_SUCCESS_STATUS_CODE) {
            return failure(provider, "Провайдер вернул ошибку", statusCode);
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
        long delayMs = INITIAL_RETRY_DELAY_MS;

        while (true) {
            HttpResponse<String> response = providerClient.get(provider, productId, timeout);

            if (!isRetryableStatus(response.statusCode()) || retriesRemaining == 0) {
                return response;
            }

            sleeper.sleep(delayMs);
            delayMs = Math.min(delayMs * 2, MAX_RETRY_DELAY_MS);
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

            if (cause instanceof Error error) {
                throw error;
            }

            throw new IllegalStateException("Неожиданная ошибка выполнения задачи провайдера", cause);
        }
    }

    private static String errorReason(Exception exception) {
        String message = exception.getMessage();

        return message == null || message.isBlank() ? exception.getClass().getName() : message;
    }

    private static boolean isValidHttpStatus(int statusCode) {
        return statusCode >= MIN_HTTP_STATUS_CODE && statusCode <= MAX_HTTP_STATUS_CODE;
    }

    private static boolean isRetryableStatus(int statusCode) {
        return statusCode == TOO_MANY_REQUESTS_STATUS_CODE
                || (statusCode >= FIRST_SERVER_ERROR_STATUS_CODE && statusCode <= LAST_SERVER_ERROR_STATUS_CODE);
    }

    @FunctionalInterface
    interface Sleeper {
        void sleep(long delayMs) throws InterruptedException;
    }

    private record ProviderOutcome(
            String providerId, List<Offer> offers, Optional<ProviderError> error, boolean successful) {

        private ProviderOutcome {
            offers = List.copyOf(offers);
        }
    }
}
