package academy.dealradar.domain;

public record Offer(
        String productId,
        String providerId,
        String title,
        Money price,
        String url,
        boolean available,
        int deliveryDays) {

    public Offer {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }
        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("ID провайдера не должен быть пустым");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название товара не должно быть пустым");
        }
        if (price == null) {
            throw new IllegalArgumentException("У оффера должна быть цена");
        }
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL не должен быть пустым");
        }
        if (deliveryDays < 0) {
            throw new IllegalArgumentException("Срок доставки не может быть отрицательным");
        }
    }
}
