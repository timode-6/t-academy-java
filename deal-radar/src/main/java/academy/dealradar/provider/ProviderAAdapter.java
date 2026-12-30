package academy.dealradar.provider;

import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public final class ProviderAAdapter implements ProviderAdapter {

    @Override
    public List<Offer> parse(String json, String productId, String providerId) {
        JsonNode root = JsonFields.readObject(json);

        if (root.isEmpty()) {
            return List.of();
        }

        String title = JsonFields.requiredText(root, "title");
        long price = JsonFields.requiredLong(root, "price");
        String currency = JsonFields.requiredText(root, "currency");
        int deliveryDays = JsonFields.requiredInt(root, "deliveryDays");
        boolean available = JsonFields.requiredBoolean(root, "inStock");
        String url = JsonFields.requiredText(root, "link");

        return List.of(
                new Offer(productId, providerId, title, new Money(price, currency), url, available, deliveryDays));
    }
}
