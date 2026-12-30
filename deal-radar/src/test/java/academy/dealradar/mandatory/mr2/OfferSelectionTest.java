package academy.dealradar.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import academy.dealradar.service.OfferSelector;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: выбор лучшего предложения. */
@DisplayName("MR2. Выбор лучшего предложения")
class OfferSelectionTest {

    private static final String PRODUCT_ID = "headphones-x";
    private static final String TITLE = "Наушники X";
    private static final String URL = "https://partner.example/headphones-x";

    private static final String RUB = "RUB";
    private static final String USD = "USD";

    private static final String PROVIDER_A = "provider-a";
    private static final String PROVIDER_B = "provider-b";
    private static final String PROVIDER_C = "provider-c";

    private static final long FIRST_PRICE = 749099L;
    private static final long CHEAPEST_PRICE = 749001L;
    private static final long LAST_PRICE = 749050L;
    private static final long TIE_PRICE = 739000L;

    private static final int FAST_DELIVERY = 2;
    private static final int MEDIUM_DELIVERY = 3;
    private static final int SLOW_DELIVERY = 5;
    private static final int VERY_SLOW_DELIVERY = 10;

    private final OfferSelector selector = new OfferSelector();

    @Test
    @DisplayName("Выбирается минимальная цена")
    void cheapestOfferWins() {
        Offer first = offer(PROVIDER_A, FIRST_PRICE, RUB, true, FAST_DELIVERY);
        Offer cheapest = offer(PROVIDER_B, CHEAPEST_PRICE, RUB, true, VERY_SLOW_DELIVERY);
        Offer last = offer(PROVIDER_C, LAST_PRICE, RUB, true, MEDIUM_DELIVERY);

        var result = selector.selectBest(List.of(first, cheapest, last), RUB);

        assertEquals(cheapest, result.orElseThrow());
    }

    @Test
    @DisplayName("При равной цене выигрывает меньший срок доставки")
    void deliveryBreaksPriceTie() {
        Offer providerB = offer(PROVIDER_B, TIE_PRICE, RUB, true, SLOW_DELIVERY);
        Offer providerC = offer(PROVIDER_C, TIE_PRICE, RUB, true, MEDIUM_DELIVERY);

        var result = selector.selectBest(List.of(providerB, providerC), RUB);

        assertEquals(providerC, result.orElseThrow());
    }

    @Test
    @DisplayName("При полном равенстве выигрывает лексикографически меньший providerId")
    void providerIdBreaksFullTie() {
        Offer providerB = offer(PROVIDER_B, TIE_PRICE, RUB, true, MEDIUM_DELIVERY);
        Offer providerA = offer(PROVIDER_A, TIE_PRICE, RUB, true, MEDIUM_DELIVERY);

        var firstOrder = selector.selectBest(List.of(providerB, providerA), RUB);

        var reversedOrder = selector.selectBest(List.of(providerA, providerB), RUB);

        assertEquals(providerA, firstOrder.orElseThrow());
        assertEquals(providerA, reversedOrder.orElseThrow());
    }

    @Test
    @DisplayName("Недоступные офферы не участвуют в выборе")
    void unavailableOffersAreIgnored() {
        Offer unavailable = offer(PROVIDER_A, CHEAPEST_PRICE, RUB, false, FAST_DELIVERY);

        Offer available = offer(PROVIDER_B, FIRST_PRICE, RUB, true, SLOW_DELIVERY);

        var result = selector.selectBest(List.of(unavailable, available), RUB);

        assertEquals(available, result.orElseThrow());

        Offer unavailableRub = offer(PROVIDER_A, CHEAPEST_PRICE, RUB, false, FAST_DELIVERY);

        Offer availableUsd = offer(PROVIDER_B, FIRST_PRICE, USD, true, SLOW_DELIVERY);

        var noEligibleOffers = selector.selectBest(List.of(unavailableRub, availableUsd), RUB);

        assertTrue(noEligibleOffers.isEmpty());
    }

    private static Offer offer(
            String providerId, long amountMinor, String currency, boolean available, int deliveryDays) {

        return new Offer(PRODUCT_ID, providerId, TITLE, new Money(amountMinor, currency), URL, available, deliveryDays);
    }
}
