package academy.dealradar.service;

import academy.dealradar.domain.Offer;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class OfferSelector {

    private static final Comparator<Offer> OFFER_ORDER = Comparator.comparingLong(
                    (Offer offer) -> offer.price().amountMinor())
            .thenComparingInt(Offer::deliveryDays)
            .thenComparing(Offer::providerId);

    public Optional<Offer> selectBest(List<Offer> offers, String currency) {
        return offers.stream()
                .filter(Offer::available)
                .filter(offer -> offer.price().currency().equals(currency))
                .min(OFFER_ORDER);
    }
}
