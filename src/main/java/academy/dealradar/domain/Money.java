package academy.dealradar.domain;

import java.util.Locale;

public record Money(long amountMinor, String currency) {
    private static final long MINOR_UNITS_PER_MAJOR_UNIT = 100L;

    public Money {
        if (amountMinor < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Валюта должна быть задана");
        }
    }

    public String format() {
        long majorUnits = amountMinor() / MINOR_UNITS_PER_MAJOR_UNIT;
        long minorUnits = amountMinor() % MINOR_UNITS_PER_MAJOR_UNIT;

        return String.format(Locale.ROOT, "%d.%02d %s", majorUnits, minorUnits, currency());
    }
}
