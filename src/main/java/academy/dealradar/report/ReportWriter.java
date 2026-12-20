package academy.dealradar.report;

import academy.dealradar.domain.Alert;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportWriter {

    private static final ObjectMapper MAPPER = createMapper();

    public void write(RunReport report, Path output, ReportFormat format) {
        if (report == null) {
            throw new IllegalArgumentException("Отчёт не должен быть null");
        }

        if (output == null) {
            throw new IllegalArgumentException("Путь к файлу не должен быть null");
        }

        if (format == null) {
            throw new IllegalArgumentException("Формат отчёта должен быть задан");
        }

        String content =
                switch (format) {
                    case JSON -> toJson(report);
                    case MD -> toMarkdown(report);
                    case HTML -> HtmlReport.render(report);
                };

        Path absoluteOutput = output.toAbsolutePath();
        Path parent = absoluteOutput.getParent();

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(absoluteOutput, content, StandardCharsets.UTF_8);

        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось записать отчёт: " + output, exception);
        }
    }

    private String toJson(RunReport report) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(report);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Не удалось сформировать JSON-отчёт", exception);
        }
    }

    private String toMarkdown(RunReport report) {
        StringBuilder markdown = new StringBuilder();

        markdown.append("# Deal Radar Report\n\n");
        markdown.append("**Время запуска:** ").append(report.generatedAt()).append("\n\n");
        for (ProductReport product : report.products()) {
            appendProduct(markdown, product);
        }

        return markdown.toString();
    }

    private void appendProduct(StringBuilder markdown, ProductReport product) {

        markdown.append("## Товар: ").append(product.productId()).append("\n\n");

        markdown.append("**Статус:** `").append(product.status()).append("`\n\n");

        markdown.append("### Лучшее предложение\n\n");

        if (product.bestOffer() == null) {
            markdown.append("Лучшее предложение отсутствует.\n\n");
        } else {
            appendOffer(markdown, product.bestOffer());
            markdown.append("\n");
        }

        markdown.append("### Все предложения\n\n");

        if (product.offers().isEmpty()) {
            markdown.append("Предложения не найдены.\n\n");
        } else {
            for (Offer offer : product.offers()) {
                appendOffer(markdown, offer);
            }

            markdown.append("\n");
        }

        markdown.append("### Ошибки провайдеров\n\n");

        if (product.providerErrors().isEmpty()) {
            markdown.append("Ошибок нет.\n\n");
        } else {
            for (ProviderError error : product.providerErrors()) {
                appendProviderError(markdown, error);
            }

            markdown.append("\n");
        }

        markdown.append("### Уведомления\n\n");

        if (product.alerts().isEmpty()) {
            markdown.append("Уведомлений нет.\n\n");
        } else {
            for (Alert alert : product.alerts()) {
                appendAlert(markdown, alert);
            }

            markdown.append("\n");
        }
    }

    private void appendOffer(StringBuilder markdown, Offer offer) {

        markdown.append("- **").append(escapeMarkdown(offer.title())).append("**\n");

        markdown.append("  - Провайдер: `")
                .append(escapeCode(offer.providerId()))
                .append("`\n");

        markdown.append("  - Цена: ").append(offer.price().format()).append("\n");

        markdown.append("  - Наличие: ")
                .append(offer.available() ? "Да" : "Нет")
                .append("\n");

        markdown.append("  - Доставка: ").append(offer.deliveryDays()).append(" дн.\n");

        markdown.append("  - URL: `").append(escapeCode(offer.url())).append("`\n");
    }

    private void appendProviderError(StringBuilder markdown, ProviderError error) {

        markdown.append("- **")
                .append(escapeMarkdown(error.providerId()))
                .append("**: ")
                .append(escapeMarkdown(error.reason()));

        if (error.statusCode() != null) {
            markdown.append(" (HTTP ").append(error.statusCode()).append(")");
        }

        markdown.append("\n");
    }

    private void appendAlert(StringBuilder markdown, Alert alert) {

        markdown.append("- `").append(alert.type().code()).append("`");

        markdown.append(" — цена: ").append(alert.price().format());

        markdown.append(", провайдер: `").append(escapeCode(alert.providerId())).append("`\n");
    }

    private String escapeMarkdown(String value) {
        return value.replace("\\", "\\\\")
                .replace("*", "\\*")
                .replace("_", "\\_")
                .replace("[", "\\[")
                .replace("]", "\\]")
                .replace("#", "\\#");
    }

    private String escapeCode(String value) {
        return value.replace("`", "\\`");
    }

    private static ObjectMapper createMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }
}
