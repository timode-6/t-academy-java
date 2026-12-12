package academy.dealradar.provider;

import academy.dealradar.config.ProviderConfig;
import academy.dealradar.domain.Offer;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public final class ProviderAClient {

    private static final int SUCCESS_STATUS_CODE = 200;
    private static final int FIRST_NON_SUCCESS_STATUS_CODE = 300;

    private final HttpClient httpClient;

    public ProviderAClient() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public ProviderAClient(int timeoutMs) {
        this();

        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("Таймаут должен быть положительным");
        }
    }

    public Offer fetch(ProviderConfig provider, String productId) throws IOException, InterruptedException {
        return fetchOptional(provider, productId)
                .orElseThrow(() -> new IllegalArgumentException("Provider A не вернул предложений"));
    }

    public Optional<Offer> fetchOptional(ProviderConfig provider, String productId)
            throws IOException, InterruptedException {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }

        String separator = provider.url().getRawQuery() == null ? "?" : "&";

        URI requestUri = URI.create(provider.url().toASCIIString()
                + separator
                + "product="
                + URLEncoder.encode(productId, StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder().uri(requestUri).GET().build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() < SUCCESS_STATUS_CODE || response.statusCode() >= FIRST_NON_SUCCESS_STATUS_CODE) {
            throw new IOException("Provider A вернул HTTP " + response.statusCode());
        }

        return ProviderAParser.parse(response.body(), productId, provider.id());
    }
}
