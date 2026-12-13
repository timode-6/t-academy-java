package academy.dealradar.provider;

import academy.dealradar.domain.Offer;
import java.util.List;

public interface ProviderAdapter {

    List<Offer> parse(String json, String productId, String providerId);
}
