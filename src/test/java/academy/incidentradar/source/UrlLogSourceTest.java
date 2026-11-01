package academy.incidentradar.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.incidentradar.support.CliRunner;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import org.junit.jupiter.api.Test;

class UrlLogSourceTest {

    @Test
    void remote500ExitsWithOne() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);

        server.createContext("/error", exchange -> {
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });

        server.start();

        try {
            String url = "http://"
                    + server.getAddress().getHostString()
                    + ":"
                    + server.getAddress().getPort()
                    + "/error";

            CliRunner.Result result = CliRunner.run("--path", url);

            assertEquals(1, result.exitCode(), result.toString());
            assertTrue(result.stderr().contains("HTTP-запрос завершился ошибкой со статусом: 500"), result.toString());
        } finally {
            server.stop(0);
        }
    }
}
