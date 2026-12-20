package academy.dealradar.report;

import java.time.Instant;
import java.util.List;

public record RunReport(Instant generatedAt, List<ProductReport> products) {

    public RunReport {
        if (generatedAt == null) {
            throw new IllegalArgumentException("Время формирования отчёта должно быть задано");
        }

        if (products == null) {
            throw new IllegalArgumentException("Список отчётов по товарам не должен быть null");
        }

        if (products.stream().anyMatch(product -> product == null)) {
            throw new IllegalArgumentException("Отчёт не должен содержать null вместо товара");
        }

        products = List.copyOf(products);
    }
}
