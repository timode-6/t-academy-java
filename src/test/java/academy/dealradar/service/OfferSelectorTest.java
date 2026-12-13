package academy.dealradar.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OfferSelectorTest {

    private static final String PRODUCT_ID = "headphones-x";
    private static final String PROVIDER_ID = "provider-a";
    private static final String TITLE = "Наушники X";
    private static final String CURRENCY = "RUB";
    private static final String URL = "https://partner-a.example/headphones-x";

    private static final long FIRST_PRICE_MINOR = 749099L;
    private static final long CHEAPEST_PRICE_MINOR = 749001L;
    private static final long LAST_PRICE_MINOR = 749050L;

    private static final int DELIVERY_DAYS = 2;

    @Test
    @DisplayName("Выбирает предложение с минимальной ценой")
    void selectsLowestPrice() {
        Offer first = offer(FIRST_PRICE_MINOR);
        Offer cheapest = offer(CHEAPEST_PRICE_MINOR);
        Offer last = offer(LAST_PRICE_MINOR);

        var result = new OfferSelector().selectBest(List.of(first, cheapest, last), "RUB");

        assertEquals(cheapest, result.orElseThrow());
    }

    private static Offer offer(long amountMinor) {
        return new Offer(PRODUCT_ID, PROVIDER_ID, TITLE, new Money(amountMinor, CURRENCY), URL, true, DELIVERY_DAYS);
    }
}
