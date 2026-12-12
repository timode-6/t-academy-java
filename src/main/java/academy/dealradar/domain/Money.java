package academy.dealradar.domain;

public record Money(long amountMinor, String currency) {

    public Money {
        if (amountMinor < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Валюта должна быть задана");
        }
    }
}
