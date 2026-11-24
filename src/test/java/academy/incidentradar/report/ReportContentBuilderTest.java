package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.stats.Statistics;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportContentBuilderTest {

    private final ReportContentBuilder builder = new ReportContentBuilder();

    @Test
    void buildsAllStandardSections() {
        ReportData data = ReportData.from(new Statistics(), List.of("access.log"));

        ReportContent content = builder.build(data);

        assertThat(content.title()).isEqualTo("Отчет Incident Radar");
        assertThat(content.sections())
                .extracting(ReportContent.Section::title)
                .containsExactly(
                        "Файлы",
                        "Общая статистика",
                        "Коды ответов",
                        "Протоколы",
                        "Запросы по дням недели",
                        "Популярные ресурсы",
                        "Размер ответов (байты)");
    }

    @Test
    void buildsFileSection() {
        ReportData data = ReportData.from(new Statistics(), List.of("access.log", "error.log"));

        ReportContent content = builder.build(data);

        ReportContent.Section filesSection = content.sections().get(0);

        assertThat(filesSection.tables().get(0).headers()).containsExactly("Файл");
        assertThat(filesSection.tables().get(0).rows()).containsExactly(List.of("access.log"), List.of("error.log"));
    }

    @Test
    void omitsComparisonSectionsWhenComparisonIsAbsent() {
        ReportData data = ReportData.from(new Statistics(), List.of());

        ReportContent content = builder.build(data);

        assertThat(content.sections())
                .extracting(ReportContent.Section::title)
                .doesNotContain("Сравнение периодов", "Сравнение кодов ответов");
    }
}
