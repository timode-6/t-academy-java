package academy.cashbackmerge.simulation;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Что попадает в HTML-отчёт */
@DisplayName("Отчёт в HTML")
class HtmlReportViewTest {

    private static final CampaignConfig CONFIG = new CampaignConfig(
            4,
            100,
            List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
            List.of(new RewardTier(8, 150), new RewardTier(32, 2000)),
            32,
            new BigDecimal("0.20"));

    private static final SimulationReport REPORT = new SimulationReport(
            CONFIG,
            Strategy.RANDOM,
            42L,
            List.of(
                    new PlayerResult(8, 150, 40),
                    new PlayerResult(32, 2000, 300),
                    new PlayerResult(32, 2000, 300),
                    new PlayerResult(32, 2000, 300),
                    new PlayerResult(32, 2000, 300)));

    @Test
    @DisplayName("Страница целиком: от DOCTYPE до закрывающего html, в UTF-8")
    void isCompletePage() {
        assertThat(HtmlReportView.render(REPORT))
                .startsWith("<!DOCTYPE html>")
                .contains("<meta charset=\"UTF-8\">")
                .endsWith("</html>\n");
    }

    @Test
    @DisplayName("Те же параметры, что в Markdown-отчёте, и подсвеченный статус")
    void hasRunParametersAndStatus() {
        assertThat(HtmlReportView.render(REPORT))
                .contains("<tr><td>Игроков</td><td>5</td></tr>")
                .contains("<tr><td>Размер поля</td><td>4x4</td></tr>")
                .contains("<tr><td>Seed</td><td>42</td></tr>")
                .contains("<tr><td>Стратегия</td><td>random</td></tr>")
                .contains("<tr><td>Игроков с максимальной наградой</td><td>4 из 5</td></tr>")
                .contains("<td class=\"FAILED\">FAILED</td>");
    }

    @Test
    @DisplayName("Полоска в распределении длиной в долю игроков")
    void distributionBarsFollowShares() {
        assertThat(HtmlReportView.render(REPORT))
                .contains("<tr><td>8%</td><td>1</td><td>0.2000</td>"
                        + "<td class=\"bar\"><div class=\"fill\" style=\"width: 20.00%\"></div></td></tr>")
                .contains("<tr><td>2000</td><td>4</td><td>0.8000</td>"
                        + "<td class=\"bar\"><div class=\"fill\" style=\"width: 80.00%\"></div></td></tr>");
    }

    @Test
    @DisplayName("Шкала бизнес-ограничения: полоса - доля с максимальной наградой, черта - допустимая доля")
    void scaleShowsActualAndAllowedShare() {
        assertThat(HtmlReportView.render(REPORT))
                .contains("<div class=\"scale\"><div class=\"fill\" style=\"width: 80.00%\"></div>"
                        + "<div class=\"limit\" style=\"left: 20%\"></div></div>");
    }
}
