package academy.dealradar.provider;

import academy.dealradar.domain.Offer;
import java.util.List;

public final class ProviderAAdapter implements ProviderAdapter {

    @Override
    public List<Offer> parse(String json, String productId, String providerId) {
        return ProviderAParser.parse(json, productId, providerId).stream().toList();
    }
}
