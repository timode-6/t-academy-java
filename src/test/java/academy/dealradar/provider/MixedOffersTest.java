package academy.dealradar.provider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MixedOffersTest {

    @Test
    @DisplayName("B — отрицательная цена второго предложения делает весь ответ некорректным")
    void rejectsMixedItems() {
        String json = """
                {
                  "items": [
                    {
                      "name": "X",
                      "cost": {"amount": 100, "currencyCode": "RUB"},
                      "shipping": {"days": 2},
                      "available": true,
                      "url": "https://b.example/1"
                    },
                    {
                      "name": "X",
                      "cost": {"amount": -1, "currencyCode": "RUB"},
                      "shipping": {"days": 1},
                      "available": true,
                      "url": "https://b.example/2"
                    }
                  ]
                }
                """;

        var adapter = new ProviderBAdapter();

        var error = assertThrows(IllegalArgumentException.class, () -> adapter.parse(json, "x", "provider-b"));

        assertEquals("Цена не может быть отрицательной", error.getMessage());
    }

    @Test
    @DisplayName("C — отрицательная цена второго предложения делает весь ответ некорректным")
    void rejectsMixedOffers() {
        String json = """
                {
                  "offers": [
                    {
                      "caption": "X",
                      "price_rub_minor": 100,
                      "in_stock": true,
                      "delivery_days": 2,
                      "deeplink": "https://c.example/1"
                    },
                    {
                      "caption": "X",
                      "price_rub_minor": -1,
                      "in_stock": true,
                      "delivery_days": 1,
                      "deeplink": "https://c.example/2"
                    }
                  ]
                }
                """;

        var adapter = new ProviderCAdapter();

        var error = assertThrows(IllegalArgumentException.class, () -> adapter.parse(json, "x", "provider-c"));

        assertEquals("Цена не может быть отрицательной", error.getMessage());
    }
}
