package academy.dealradar.provider;

import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.util.Optional;

public final class ProviderAParser {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    private ProviderAParser() {}

    static Optional<Offer> parse(String json, String productId, String providerId) {
        try {
            JsonNode root = MAPPER.readTree(json);

            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("Ответ Provider A должен быть JSON-объектом");
            }

            if (root.isEmpty()) {
                return Optional.empty();
            }

            String title = JsonFields.requiredText(root, "title");
            long price = JsonFields.requiredLong(root, "price");
            String currency = JsonFields.requiredText(root, "currency");
            int deliveryDays = JsonFields.requiredInt(root, "deliveryDays");
            boolean available = JsonFields.requiredBoolean(root, "inStock");
            String url = JsonFields.requiredText(root, "link");

            return Optional.of(
                    new Offer(productId, providerId, title, new Money(price, currency), url, available, deliveryDays));

        } catch (IOException exception) {
            throw new IllegalArgumentException("Некорректный JSON от Provider A", exception);
        }
    }

    static JsonNode requiredField(JsonNode root, String name) {
        JsonNode value = root.get(name);

        if (value == null || value.isNull()) {
            throw new IllegalArgumentException("Отсутствует поле: " + name);
        }

        return value;
    }

    static String requiredText(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isTextual() || value.asText().isBlank()) {
            throw new IllegalArgumentException("Поле должно содержать текст: " + name);
        }

        return value.asText();
    }

    static long requiredLong(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isIntegralNumber() || !value.canConvertToLong()) {
            throw new IllegalArgumentException("Поле должно содержать целое число: " + name);
        }

        return value.longValue();
    }

    static int requiredInt(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isIntegralNumber() || !value.canConvertToInt()) {
            throw new IllegalArgumentException("Поле должно содержать целое число: " + name);
        }

        return value.intValue();
    }

    static boolean requiredBoolean(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isBoolean()) {
            throw new IllegalArgumentException("Поле должно содержать boolean: " + name);
        }

        return value.booleanValue();
    }
}
