package academy.dealradar.report;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.dealradar.domain.Alert;
import academy.dealradar.domain.AlertType;
import academy.dealradar.domain.CheckStatus;
import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HtmlReportTest {

    @Test
    void escapesPartnerTextAndShowsWinnerAlertsAndErrors(@TempDir Path temp) throws IOException {

        var offer = new Offer("x", "a", "<script>alert(1)</script>", new Money(105, "RUB"), "https://a.test", true, 1);

        var other = new Offer("x", "c", "Нет на складе", new Money(10, "RUB"), "https://c.test", false, 2);

        var product = new ProductReport(
                "x",
                CheckStatus.DEGRADED,
                List.of(offer, other),
                offer,
                List.of(new ProviderError("b", "A & B", 500)),
                List.of(new Alert("x", AlertType.PRICE_DROP, offer.price(), "a")));

        var failed = new ProductReport(
                "y", CheckStatus.FAILED, List.of(), null, List.of(new ProviderError("a", "Таймаут", null)), List.of());

        Path file = temp.resolve("report.html");

        new ReportWriter().write(new RunReport(Instant.EPOCH, List.of(product, failed)), file, ReportFormat.HTML);

        String html = Files.readString(file);

        assertFalse(html.contains("<script>"));
        assertTrue(html.contains("&lt;script&gt;"));
        assertTrue(html.contains("A &amp; B (HTTP 500)"));
        assertTrue(html.contains("Нет на складе"));
        assertTrue(html.contains("Лучшее предложение · a"));
        assertTrue(html.contains("1.05 RUB"));
        assertTrue(html.contains("price_drop"));
        assertTrue(html.contains("FAILED"));
        assertTrue(html.contains(Instant.EPOCH.toString()));
    }
}
