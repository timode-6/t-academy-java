package academy.dealradar.config;

public record ProductConfig(String id, long targetPriceMinor) {

    public ProductConfig {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }

        if (targetPriceMinor < 0) {
            throw new IllegalArgumentException("Целевая цена не может быть отрицательной");
        }
    }
}
