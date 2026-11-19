package academy.incidentradar.report;

import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class AdocReportGenerator implements ReportGenerator {

    private static final Locale RUSSIAN_LOCALE = Locale.forLanguageTag("ru");

    @Override
    public String generate(ReportData data) {
        StringBuilder report = new StringBuilder();

        report.append("= Отчет Incident Radar\n\n");

        report.append("== Файлы\n\n");
        appendFiles(report, data.files());
        report.append("\n");

        appendGeneralStatistics(report, data);
        appendResponseCodes(report, data);
        appendProtocols(report, data);
        appendWeekdays(report, data);
        appendResources(report, data);
        appendResponseSize(report, data);
        appendComparison(report, data);

        return report.toString();
    }

    private void appendGeneralStatistics(StringBuilder report, ReportData data) {
        report.append("== Общая статистика\n\n");
        appendTableHeader(report, "1,1");
        report.append("| Метрика | Значение\n");
        report.append("| Всего запросов | ").append(data.totalRequestsCount()).append("\n");
        report.append("|===\n");
    }

    private void appendResponseCodes(StringBuilder report, ReportData data) {
        report.append("\n== Коды ответов\n\n");
        appendTableHeader(report, "1,1");
        report.append("| Код | Количество\n");

        data.responseCodes()
                .forEach((code, count) -> report.append("| ")
                        .append(code)
                        .append(" ")
                        .append(HttpStatusNames.getName(code))
                        .append(" | ")
                        .append(count)
                        .append("\n"));

        report.append("|===\n");
    }

    private void appendProtocols(StringBuilder report, ReportData data) {
        report.append("\n== Протоколы\n\n");
        appendTableHeader(report, "1,1");
        report.append("| Протокол | Количество\n");

        data.protocols()
                .forEach((protocol, count) -> report.append("| ")
                        .append(escapeAdoc(protocol))
                        .append(" | ")
                        .append(count)
                        .append("\n"));

        report.append("|===\n");
    }

    private void appendWeekdays(StringBuilder report, ReportData data) {
        report.append("\n== Запросы по дням недели\n\n");
        appendTableHeader(report, "1,1");
        report.append("| День недели | Количество\n");

        data.requestsByDayOfWeek()
                .forEach((day, count) -> report.append("| ")
                        .append(day.getDisplayName(TextStyle.FULL, RUSSIAN_LOCALE))
                        .append(" | ")
                        .append(count)
                        .append("\n"));

        report.append("|===\n");
    }

    private void appendResources(StringBuilder report, ReportData data) {
        report.append("\n== Популярные ресурсы\n\n");
        appendTableHeader(report, "1,1");
        report.append("| Ресурс | Количество\n");

        for (ResourceReport resource : data.resources()) {
            report.append("| ")
                    .append(escapeAdoc(resource.resource()))
                    .append(" | ")
                    .append(resource.count())
                    .append("\n");
        }

        report.append("|===\n");
    }

    private void appendResponseSize(StringBuilder report, ReportData data) {
        ResponseSizeReport responseSize = data.responseSizeInBytes();

        report.append("\n== Размер ответов (байты)\n\n");
        appendTableHeader(report, "1,1");
        report.append("| Метрика | Значение\n");
        report.append("| Среднее | ")
                .append(MetricDeltaFormatter.formatAverage(responseSize.average()))
                .append("\n");
        report.append("| Максимум | ").append(responseSize.max()).append("\n");
        report.append("| p95 | ").append(responseSize.p95()).append("\n");
        report.append("|===\n");
    }

    private void appendTableHeader(StringBuilder report, String columns) {
        report.append("[cols=\"").append(columns).append("\", options=\"header\"]\n");
        report.append("|===\n");
    }

    private String escapeAdoc(String value) {
        return value.replace("|", "{vbar}");
    }

    private void appendFiles(StringBuilder report, List<String> files) {
        appendTableHeader(report, "1");
        report.append("| Файл\n");

        for (String file : files) {
            report.append("| ").append(escapeAdoc(file)).append("\n");
        }

        report.append("|===\n");
    }

    private void appendComparison(StringBuilder report, ReportData data) {
        ComparisonReport comparison = data.comparison();

        if (comparison == null) {
            return;
        }

        ComparisonDeltaReport deltas = comparison.delta();

        ResponseSizeReport mainSize = data.responseSizeInBytes();
        ResponseSizeReport comparisonSize = comparison.responseSizeInBytes();

        report.append("\n== Сравнение периодов\n\n");
        appendTableHeader(report, "1,1,1,1,1");
        report.append("| Метрика | Основной период | Сравнительный период | Изменение | Изменение, %\n");

        appendMetricRow(
                report,
                "Всего запросов",
                String.valueOf(data.totalRequestsCount()),
                String.valueOf(comparison.totalRequestsCount()),
                deltas.totalRequests(),
                false);

        appendMetricRow(
                report,
                "Средний размер ответа (байты)",
                MetricDeltaFormatter.formatAverage(mainSize.average()),
                MetricDeltaFormatter.formatAverage(comparisonSize.average()),
                deltas.averageResponseSize(),
                true);

        appendMetricRow(
                report,
                "Максимальный размер ответа (байты)",
                String.valueOf(mainSize.max()),
                String.valueOf(comparisonSize.max()),
                deltas.maxResponseSize(),
                false);

        appendMetricRow(
                report,
                "p95 размера ответа (байты)",
                String.valueOf(mainSize.p95()),
                String.valueOf(comparisonSize.p95()),
                deltas.p95ResponseSize(),
                false);

        report.append("|===\n");

        appendComparisonResponseCodes(report, data, comparison, deltas);
    }

    private void appendMetricRow(
            StringBuilder report,
            String metric,
            String mainValue,
            String comparisonValue,
            MetricDelta delta,
            boolean average) {

        report.append("| ")
                .append(metric)
                .append(" | ")
                .append(mainValue)
                .append(" | ")
                .append(comparisonValue)
                .append(" | ")
                .append(
                        average
                                ? MetricDeltaFormatter.formatAverageDelta(delta)
                                : MetricDeltaFormatter.formatAbsoluteDelta(delta))
                .append(" | ")
                .append(MetricDeltaFormatter.formatPercentageDelta(delta))
                .append("\n");
    }

    private void appendComparisonResponseCodes(
            StringBuilder report, ReportData data, ComparisonReport comparison, ComparisonDeltaReport deltas) {

        report.append("\n=== Сравнение кодов ответов\n\n");
        appendTableHeader(report, "1,1,1,1,1");
        report.append("| Код | Основной период | Сравнительный период | Изменение | Изменение, %\n");

        deltas.responseCodes()
                .forEach((code, delta) -> report.append("| ")
                        .append(code)
                        .append(" ")
                        .append(HttpStatusNames.getName(code))
                        .append(" | ")
                        .append(data.responseCodes().getOrDefault(code, 0L))
                        .append(" | ")
                        .append(comparison.responseCodes().getOrDefault(code, 0L))
                        .append(" | ")
                        .append(MetricDeltaFormatter.formatAbsoluteDelta(delta))
                        .append(" | ")
                        .append(MetricDeltaFormatter.formatPercentageDelta(delta))
                        .append("\n"));

        report.append("|===\n");
    }
}
