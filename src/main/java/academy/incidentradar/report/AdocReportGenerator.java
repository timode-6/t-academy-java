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
                .append(String.format(Locale.ROOT, "%.2f", responseSize.average()))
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
}
