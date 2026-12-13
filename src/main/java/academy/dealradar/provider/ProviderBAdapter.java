package academy.dealradar.provider;

import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ProviderBAdapter implements ProviderAdapter {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    @Override
    public List<Offer> parse(String json, String productId, String providerId) {
        try {
            JsonNode root = MAPPER.readTree(json);

            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("Ответ Provider B должен быть JSON-объектом");
            }

            JsonNode items = JsonFields.requiredField(root, "items");

            if (!items.isArray()) {
                throw new IllegalArgumentException("Поле items должно содержать массив");
            }

            List<Offer> offers = new ArrayList<>();

            for (JsonNode item : items) {
                if (!item.isObject()) {
                    throw new IllegalArgumentException("Элемент items должен быть JSON-объектом");
                }

                String title = JsonFields.requiredText(item, "name");

                JsonNode cost = JsonFields.requiredField(item, "cost");
                if (!cost.isObject()) {
                    throw new IllegalArgumentException("Поле cost должно быть JSON-объектом");
                }

                long amount = JsonFields.requiredLong(cost, "amount");
                String currency = JsonFields.requiredText(cost, "currencyCode");

                JsonNode shipping = JsonFields.requiredField(item, "shipping");
                if (!shipping.isObject()) {
                    throw new IllegalArgumentException("Поле shipping должно быть JSON-объектом");
                }

                int deliveryDays = JsonFields.requiredInt(shipping, "days");
                boolean available = JsonFields.requiredBoolean(item, "available");
                String url = JsonFields.requiredText(item, "url");

                offers.add(new Offer(
                        productId, providerId, title, new Money(amount, currency), url, available, deliveryDays));
            }

            return List.copyOf(offers);

        } catch (IOException exception) {
            throw new IllegalArgumentException("Некорректный JSON от Provider B", exception);
        }
    }
}
