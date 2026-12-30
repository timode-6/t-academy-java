package academy.dealradar.provider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProviderAAdapterTest {

    private final ProviderAAdapter adapter = new ProviderAAdapter();

    private static final String PRODUCT_ID = "headphones-x";
    private static final String PROVIDER_ID = "provider-a";

    private static final String VALID_RESPONSE = """
            {
              "title": "Headphones",
              "price": 749000,
              "currency": "RUB",
              "deliveryDays": 2,
              "inStock": true,
              "link": "https://partner-a.example/headphones-x"
            }
            """;

    @Test
    @DisplayName("Пустой ответ возвращает отсутствие предложения")
    void emptyResponseReturnsNoOffer() {
        var result = adapter.parse("{}", PRODUCT_ID, PROVIDER_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Нулевая цена разрешена")
    void acceptsZeroPrice() {
        String json = VALID_RESPONSE.replace("\"price\": 749000", "\"price\": 0");

        var result = adapter.parse(json, PRODUCT_ID, PROVIDER_ID);

        assertEquals(1, result.size());
        assertEquals(0L, result.getFirst().price().amountMinor());
    }

    @Test
    @DisplayName("Отсутствующая или неправильная цена отклоняется")
    void rejectsMissingOrInvalidPrice() {
        String missingPrice = VALID_RESPONSE.replace("\"price\": 749000,", "");

        String stringPrice = VALID_RESPONSE.replace("\"price\": 749000", "\"price\": \"749000\"");

        String negativePrice = VALID_RESPONSE.replace("\"price\": 749000", "\"price\": -749000");

        for (String json : new String[] {missingPrice, stringPrice, negativePrice}) {
            assertThrows(IllegalArgumentException.class, () -> adapter.parse(json, PRODUCT_ID, PROVIDER_ID));
        }
    }

    @Test
    @DisplayName("Битый JSON и лишние токены отклоняются")
    void rejectsMalformedJson() {
        assertThrows(IllegalArgumentException.class, () -> adapter.parse("{", PRODUCT_ID, PROVIDER_ID));

        assertThrows(
                IllegalArgumentException.class, () -> adapter.parse(VALID_RESPONSE + "{}", PRODUCT_ID, PROVIDER_ID));
    }
}
