package academy.incidentradar.mandatory.mr1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.source.FileLogSource;
import academy.incidentradar.source.GlobLogSource;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.source.UrlLogSource;
import academy.incidentradar.support.CliRunner;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: источники логов. */
@DisplayName("MR1. Источники логов")
class LogSourceTest {

    @Test
    @DisplayName("Локальный файл читается")
    void readsLocalFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("access.log");
        List<String> expected = List.of("first log line", "second log line", "third log line");
        Files.write(file, expected);

        LogSource source = new FileLogSource(file);
        List<String> actual = new ArrayList<>();

        source.readLines(actual::add);

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Glob-маска: в отчёт попадают все подошедшие файлы")
    void readsAllFilesMatchingGlob(@TempDir Path tempDir) throws IOException {
        Path firstFile = tempDir.resolve("access-1.log");
        Path secondFile = tempDir.resolve("access-2.log");
        Path ignoredFile = tempDir.resolve("notes.txt");

        Files.write(firstFile, List.of("first matched file"));
        Files.write(secondFile, List.of("second matched file"));
        Files.write(ignoredFile, List.of("this file must be ignored"));

        LogSource source = new GlobLogSource(tempDir.resolve("*.log"));
        List<String> actual = new ArrayList<>();

        source.readLines(actual::add);

        assertTrue(actual.contains("first matched file"));
        assertTrue(actual.contains("second matched file"));
        assertFalse(actual.contains("this file must be ignored"));
    }

    @Test
    @DisplayName("Лог читается по URL")
    void readsRemoteFile() throws IOException {
        List<String> expected = List.of("first remote line", "second remote line");

        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);

        server.createContext("/access.log", exchange -> {
            byte[] body = String.join("\n", expected).getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(200, body.length);

            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });

        server.start();

        try {
            String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/access.log";

            LogSource source = new UrlLogSource(url);
            List<String> actual = new ArrayList<>();

            source.readLines(actual::add);

            assertEquals(expected, actual);
        } finally {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("URL вернул 404 -> exit code 2")
    void remote404ExitsWithTwo() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);

        server.createContext("/missing.log", exchange -> {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });

        server.start();

        try {
            String url = "http://localhost:" + server.getAddress().getPort() + "/missing.log";

            var result = CliRunner.run("--path", url);

            assertEquals(2, result.exitCode(), result.toString());
            assertTrue(result.stderr().contains("404"), result.toString());
        } finally {
            server.stop(0);
        }
    }
}
