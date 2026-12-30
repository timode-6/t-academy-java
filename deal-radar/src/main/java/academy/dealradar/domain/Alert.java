package academy.dealradar.domain;

public record Alert(String productId, AlertType type, Money price, String providerId) {

    public Alert {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }

        if (type == null) {
            throw new IllegalArgumentException("Тип уведомления должен быть задан");
        }

        if (price == null) {
            throw new IllegalArgumentException("Цена уведомления должна быть задана");
        }

        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("ID провайдера не должен быть пустым");
        }
    }
}
