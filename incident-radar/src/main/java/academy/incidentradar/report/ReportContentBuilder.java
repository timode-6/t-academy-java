package academy.incidentradar.report;

import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

class ReportContentBuilder {

    private static final Locale RUSSIAN_LOCALE = Locale.forLanguageTag("ru");
    private static final int SECTION_LEVEL = 2;
    private static final int SUBSECTION_LEVEL = 3;

    ReportContent build(ReportData data) {
        List<ReportContent.Section> sections = new ArrayList<>();

        sections.add(section(
                "Файлы",
                SECTION_LEVEL,
                table(List.of("Файл"), data.files().stream().map(List::of).toList())));

        sections.add(section(
                "Общая статистика",
                SECTION_LEVEL,
                table(
                        List.of("Метрика", "Значение"),
                        List.of(List.of("Всего запросов", String.valueOf(data.totalRequestsCount()))))));

        sections.add(section(
                "Коды ответов",
                SECTION_LEVEL,
                table(
                        List.of("Код", "Количество"),
                        data.responseCodes().entrySet().stream()
                                .map(entry -> List.of(
                                        entry.getKey() + " " + HttpStatusNames.getName(entry.getKey()),
                                        String.valueOf(entry.getValue())))
                                .toList())));

        sections.add(section(
                "Протоколы",
                SECTION_LEVEL,
                table(
                        List.of("Протокол", "Количество"),
                        data.protocols().entrySet().stream()
                                .map(entry -> List.of(entry.getKey(), String.valueOf(entry.getValue())))
                                .toList())));

        sections.add(section(
                "Запросы по дням недели",
                SECTION_LEVEL,
                table(
                        List.of("День недели", "Количество"),
                        data.requestsByDayOfWeek().entrySet().stream()
                                .map(entry -> List.of(
                                        entry.getKey().getDisplayName(TextStyle.FULL, RUSSIAN_LOCALE),
                                        String.valueOf(entry.getValue())))
                                .toList())));

        sections.add(section(
                "Популярные ресурсы",
                SECTION_LEVEL,
                table(
                        List.of("Ресурс", "Количество"),
                        data.resources().stream()
                                .map(resource -> List.of(resource.resource(), String.valueOf(resource.count())))
                                .toList())));

        appendResponseSizeSection(sections, data);
        appendComparison(sections, data);

        return new ReportContent("Отчет Incident Radar", sections);
    }

    private void appendComparison(List<ReportContent.Section> sections, ReportData data) {
        ComparisonReport comparison = data.comparison();

        if (comparison == null) {
            return;
        }

        ComparisonDeltaReport deltas = comparison.delta();
        ResponseSizeReport mainSize = data.responseSizeInBytes();
        ResponseSizeReport comparisonSize = comparison.responseSizeInBytes();

        List<List<String>> rows = new ArrayList<>();

        rows.add(metricRow(
                "Всего запросов",
                String.valueOf(data.totalRequestsCount()),
                String.valueOf(comparison.totalRequestsCount()),
                deltas.totalRequests(),
                false));

        rows.add(metricRow(
                "Средний размер ответа (байты)",
                MetricDeltaFormatter.formatAverage(mainSize.average()),
                MetricDeltaFormatter.formatAverage(comparisonSize.average()),
                deltas.averageResponseSize(),
                true));

        rows.add(metricRow(
                "Максимальный размер ответа (байты)",
                String.valueOf(mainSize.max()),
                String.valueOf(comparisonSize.max()),
                deltas.maxResponseSize(),
                false));

        rows.add(metricRow(
                "p95 размера ответа (байты)",
                String.valueOf(mainSize.p95()),
                String.valueOf(comparisonSize.p95()),
                deltas.p95ResponseSize(),
                false));

        sections.add(section(
                "Сравнение периодов",
                SECTION_LEVEL,
                table(
                        List.of("Метрика", "Основной период", "Сравнительный период", "Изменение", "Изменение, %"),
                        rows)));

        sections.add(section(
                "Сравнение кодов ответов",
                SUBSECTION_LEVEL,
                table(
                        List.of("Код", "Основной период", "Сравнительный период", "Изменение", "Изменение, %"),
                        deltas.responseCodes().entrySet().stream()
                                .map(entry -> {
                                    Integer code = entry.getKey();
                                    MetricDelta delta = entry.getValue();

                                    return List.of(
                                            code + " " + HttpStatusNames.getName(code),
                                            String.valueOf(data.responseCodes().getOrDefault(code, 0L)),
                                            String.valueOf(
                                                    comparison.responseCodes().getOrDefault(code, 0L)),
                                            MetricDeltaFormatter.formatAbsoluteDelta(delta),
                                            MetricDeltaFormatter.formatPercentageDelta(delta));
                                })
                                .toList())));
    }

    private List<String> metricRow(
            String metric, String mainValue, String comparisonValue, MetricDelta delta, boolean average) {

        return List.of(
                metric,
                mainValue,
                comparisonValue,
                average
                        ? MetricDeltaFormatter.formatAverageDelta(delta)
                        : MetricDeltaFormatter.formatAbsoluteDelta(delta),
                MetricDeltaFormatter.formatPercentageDelta(delta));
    }

    private ReportContent.Section section(String title, int level, ReportContent.Table table) {
        return new ReportContent.Section(title, level, List.of(table));
    }

    private ReportContent.Table table(List<String> headers, List<List<String>> rows) {
        return new ReportContent.Table(headers, rows);
    }

    private void appendResponseSizeSection(List<ReportContent.Section> sections, ReportData data) {
        ResponseSizeReport responseSize = data.responseSizeInBytes();

        sections.add(section(
                "Размер ответов (байты)",
                SECTION_LEVEL,
                table(
                        List.of("Метрика", "Значение"),
                        List.of(
                                List.of("Среднее", MetricDeltaFormatter.formatAverage(responseSize.average())),
                                List.of("Максимум", String.valueOf(responseSize.max())),
                                List.of("p95", String.valueOf(responseSize.p95()))))));
    }
}
