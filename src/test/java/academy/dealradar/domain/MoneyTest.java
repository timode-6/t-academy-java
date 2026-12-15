package academy.dealradar.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class MoneyTest {

    @Test
    @DisplayName("Копейки выводятся с ведущим нулём")
    void formatsMinorUnitsWithLeadingZero() {
        var money = new Money(105L, "RUB");

        assertEquals("1.05 RUB", money.format());
    }
}
