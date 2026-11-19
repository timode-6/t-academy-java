package academy.incidentradar.source;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class UrlLogSource implements LogSource {

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final URI uri;

    private static final int HTTP_SUCCESS_MIN = 200;
    private static final int HTTP_SUCCESS_MAX = 300;
    private static final int HTTP_CLIENT_ERROR_MIN = 400;
    private static final int HTTP_SERVER_ERROR_MIN = 500;

    private static final int REQUEST_TIMEOUT_SECONDS = 10;

    public UrlLogSource(String url) throws InvalidInputException {
        try {
            this.uri = URI.create(Objects.requireNonNull(url));
        } catch (NullPointerException | IllegalArgumentException exception) {
            throw new InvalidInputException("Некорректный URL: " + url, exception);
        }
    }

    @Override
    public void readLines(Consumer<String> consumer) throws IOException {
        Objects.requireNonNull(consumer);

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
                .GET()
                .build();

        try {
            HttpResponse<Stream<String>> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofLines());

            try (var lines = response.body()) {
                int statusCode = response.statusCode();

                if (statusCode >= HTTP_CLIENT_ERROR_MIN && statusCode < HTTP_SERVER_ERROR_MIN) {
                    throw new InvalidInputException("HTTP-запрос завершился ошибкой со статусом: " + statusCode);
                }

                if (statusCode < HTTP_SUCCESS_MIN || statusCode >= HTTP_SUCCESS_MAX) {
                    throw new IOException("HTTP-запрос завершился ошибкой со статусом: " + statusCode);
                }

                try {
                    lines.forEach(consumer);
                } catch (UncheckedIOException exception) {
                    throw new IOException("Не удалось прочитать тело ответа по URL: " + uri, exception.getCause());
                }
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("HTTP-запрос был прерван.", exception);
        } catch (InvalidInputException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new IOException(
                    "Не удалось получить лог по URL: " + uri
                            + ". Причина: " + exception.getClass().getSimpleName()
                            + (exception.getMessage() == null ? "" : " - " + exception.getMessage()),
                    exception);
        }
    }

    @Override
    public List<String> getFiles() {
        return List.of(uri.toString());
    }
}
