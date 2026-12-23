package academy.dealradar.cli;

import academy.dealradar.domain.Alert;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;
import academy.dealradar.report.ProductReport;
import academy.dealradar.report.RunReport;

public final class ConsoleReportPrinter {

    private ConsoleReportPrinter() {}

    public static void print(RunReport report) {

        System.out.println();
        System.out.println("==================================");
        System.out.println("       DEAL RADAR REPORT");
        System.out.println("==================================");

        System.out.println("Время запуска: " + report.generatedAt());

        for (ProductReport product : report.products()) {

            System.out.println();
            System.out.println("----------------------------------");
            System.out.println("Товар: " + product.productId());
            System.out.println("Статус: " + product.status());

            for (Offer offer : product.offers()) {
                System.out.println();
                System.out.println("Провайдер: " + offer.providerId());
                System.out.println("Название: " + offer.title());
                System.out.println("Цена: " + offer.price().format());
                System.out.println("Доступность: " + (offer.available() ? "Да" : "Нет"));
                System.out.println("Доставка: " + offer.deliveryDays() + " дн.");
                System.out.println("URL: " + offer.url());
            }

            for (ProviderError error : product.providerErrors()) {
                System.out.println();
                System.out.println(error.providerId() + " -> ERROR: " + error.reason());

                if (error.statusCode() != null) {
                    System.out.println("HTTP status: " + error.statusCode());
                }
            }

            if (product.bestOffer() != null) {
                System.out.println();
                System.out.println("Лучшее предложение: " + product.bestOffer().providerId());
                System.out.println("Лучшая цена: " + product.bestOffer().price().format());
            } else {
                System.out.println("Лучшее доступное предложение отсутствует.");
            }

            for (Alert alert : product.alerts()) {
                System.out.println();
                System.out.println("ALERT: " + alert.type().code());
                System.out.println("Цена: " + alert.price().format());
            }
        }

        System.out.println();
        System.out.println("==================================");
    }
}
