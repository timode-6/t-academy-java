package academy.dealradar.service;

import academy.dealradar.config.AppConfig;
import academy.dealradar.config.ProductConfig;
import academy.dealradar.domain.Alert;
import academy.dealradar.domain.CheckResult;
import academy.dealradar.domain.CheckStatus;
import academy.dealradar.domain.Money;
import academy.dealradar.domain.Offer;
import academy.dealradar.history.PriceHistory;
import academy.dealradar.history.PriceHistoryEntry;
import academy.dealradar.notification.FileNotifier;
import academy.dealradar.report.ProductReport;
import academy.dealradar.report.ReportFormat;
import academy.dealradar.report.ReportWriter;
import academy.dealradar.report.RunReport;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

public final class DealRadarService {

    private final PriceChecker priceChecker;
    private final AlertEvaluator alertEvaluator;
    private final PriceHistory priceHistory;
    private final ReportWriter reportWriter;
    private final @Nullable FileNotifier fileNotifier;

    public DealRadarService(
            PriceChecker priceChecker,
            AlertEvaluator alertEvaluator,
            PriceHistory priceHistory,
            ReportWriter reportWriter,
            @Nullable FileNotifier fileNotifier) {

        if (priceChecker == null) {
            throw new IllegalArgumentException("PriceChecker не должен быть null");
        }

        if (alertEvaluator == null) {
            throw new IllegalArgumentException("AlertEvaluator не должен быть null");
        }

        if (priceHistory == null) {
            throw new IllegalArgumentException("PriceHistory не должен быть null");
        }

        if (reportWriter == null) {
            throw new IllegalArgumentException("ReportWriter не должен быть null");
        }

        this.priceChecker = priceChecker;
        this.alertEvaluator = alertEvaluator;
        this.priceHistory = priceHistory;
        this.reportWriter = reportWriter;
        this.fileNotifier = fileNotifier;
    }

    public RunReport run(
            AppConfig config, List<ProductConfig> products, Optional<Path> reportPath, ReportFormat reportFormat)
            throws InterruptedException {

        if (config == null) {
            throw new IllegalArgumentException("Конфигурация не должна быть null");
        }

        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Список товаров не должен быть пустым");
        }

        if (reportPath == null) {
            throw new IllegalArgumentException("Путь к отчёту не должен быть null");
        }

        if (reportFormat == null) {
            throw new IllegalArgumentException("Формат отчёта должен быть задан");
        }

        Instant startedAt = Instant.now();

        List<ProductReport> productReports = new ArrayList<>();
        List<Alert> allAlerts = new ArrayList<>();

        for (ProductConfig product : products) {

            Optional<Money> previousBestPrice = priceHistory.previousBestPrice(product.id(), config.currency());

            CheckResult checkResult = priceChecker.check(config, product);

            Instant observedAt = Instant.now();

            CheckStatus status = determineStatus(checkResult);

            List<Alert> alerts = alertEvaluator.evaluate(product, checkResult, previousBestPrice);

            @Nullable Offer bestOffer = checkResult.bestOffer().orElse(null);

            if (bestOffer != null) {
                priceHistory.add(new PriceHistoryEntry(
                        product.id(), bestOffer.price(), observedAt, status == CheckStatus.DEGRADED));
            }

            ProductReport productReport = new ProductReport(
                    product.id(), status, checkResult.offers(), bestOffer, checkResult.providerErrors(), alerts);

            productReports.add(productReport);
            allAlerts.addAll(alerts);
        }

        RunReport runReport = new RunReport(startedAt, productReports);

        reportPath.ifPresent(path -> reportWriter.write(runReport, path, reportFormat));

        if (fileNotifier != null && !allAlerts.isEmpty()) {
            fileNotifier.append(allAlerts);
        }

        priceHistory.save();

        return runReport;
    }

    private CheckStatus determineStatus(CheckResult result) {

        if (result.successfulProviderIds().isEmpty()) {
            return CheckStatus.FAILED;
        }

        if (!result.providerErrors().isEmpty()) {
            return CheckStatus.DEGRADED;
        }

        return CheckStatus.OK;
    }
}
