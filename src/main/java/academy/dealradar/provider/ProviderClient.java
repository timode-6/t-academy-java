package academy.dealradar.provider;

import academy.dealradar.config.ProviderConfig;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public final class ProviderClient {

    private final HttpClient httpClient;

    public ProviderClient() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public HttpResponse<String> get(ProviderConfig provider, String productId, Duration timeout)
            throws IOException, InterruptedException {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }

        if (timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Таймаут должен быть положительным");
        }

        String separator = provider.url().getRawQuery() == null ? "?" : "&";

        URI requestUri = URI.create(provider.url().toASCIIString()
                + separator
                + "product="
                + URLEncoder.encode(productId, StandardCharsets.UTF_8));

        HttpRequest request =
                HttpRequest.newBuilder().uri(requestUri).timeout(timeout).GET().build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
