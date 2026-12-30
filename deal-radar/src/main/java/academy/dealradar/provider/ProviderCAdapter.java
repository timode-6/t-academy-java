package academy.dealradar.provider;

import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

public final class ProviderCAdapter implements ProviderAdapter {

    private static final String CURRENCY = "RUB";

    @Override
    public List<Offer> parse(String json, String productId, String providerId) {
        JsonNode root = JsonFields.readObject(json);
        JsonNode entries = JsonFields.requiredArray(root, "offers");

        List<Offer> offers = new ArrayList<>();

        for (JsonNode item : entries) {
            if (!item.isObject()) {
                throw new IllegalArgumentException("Элемент offers должен быть JSON-объектом");
            }

            String title = JsonFields.requiredText(item, "caption");
            long amount = JsonFields.requiredLong(item, "price_rub_minor");
            boolean available = JsonFields.requiredBoolean(item, "in_stock");
            int deliveryDays = JsonFields.requiredInt(item, "delivery_days");
            String url = JsonFields.requiredText(item, "deeplink");

            offers.add(
                    new Offer(productId, providerId, title, new Money(amount, CURRENCY), url, available, deliveryDays));
        }

        return List.copyOf(offers);
    }
}
