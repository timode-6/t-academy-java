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

public final class ProviderCAdapter implements ProviderAdapter {

    private static final String CURRENCY = "RUB";

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    @Override
    public List<Offer> parse(String json, String productId, String providerId) {
        try {
            JsonNode root = MAPPER.readTree(json);

            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("Ответ Provider C должен быть JSON-объектом");
            }

            JsonNode entries = ProviderAParser.requiredField(root, "offers");

            if (!entries.isArray()) {
                throw new IllegalArgumentException("Поле offers должно содержать массив");
            }

            List<Offer> offers = new ArrayList<>();

            for (JsonNode item : entries) {
                if (!item.isObject()) {
                    throw new IllegalArgumentException("Элемент offers должен быть JSON-объектом");
                }

                String title = ProviderAParser.requiredText(item, "caption");
                long amount = ProviderAParser.requiredLong(item, "price_rub_minor");
                boolean available = ProviderAParser.requiredBoolean(item, "in_stock");
                int deliveryDays = ProviderAParser.requiredInt(item, "delivery_days");
                String url = ProviderAParser.requiredText(item, "deeplink");

                offers.add(new Offer(
                        productId, providerId, title, new Money(amount, CURRENCY), url, available, deliveryDays));
            }

            return List.copyOf(offers);

        } catch (IOException exception) {
            throw new IllegalArgumentException("Некорректный JSON от Provider C", exception);
        }
    }
}
