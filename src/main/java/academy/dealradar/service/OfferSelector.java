package academy.dealradar.service;

import academy.dealradar.domain.Offer;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class OfferSelector {

    public Optional<Offer> selectBest(List<Offer> offers) {
        return offers.stream()
                .min(Comparator.comparingLong(offer -> offer.price().amountMinor()));
    }
}
