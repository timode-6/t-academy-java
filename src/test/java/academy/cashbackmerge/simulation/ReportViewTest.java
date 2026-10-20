package academy.cashbackmerge.simulation;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.support.CliRunner;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Что попадает в md отчёт */
@DisplayName("Отчёт в Markdown")
class ReportViewTest {

    private static final CampaignConfig CONFIG = new CampaignConfig(
            4,
            100,
            List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
            List.of(new RewardTier(8, 150), new RewardTier(32, 2000)),
            32,
            new BigDecimal("0.20"));

    @Test
    @DisplayName("В шапке отчёта: игроки, размер поля, лимит ходов, seed, стратегия и score")
    void headerHasRunParameters() {
        SimulationReport report = new SimulationReport(
                CONFIG, Strategy.RANDOM, 42L, List.of(new PlayerResult(8, 150, 40), new PlayerResult(32, 2000, 300)));

        assertThat(ReportView.render(report))
                .contains(
                        "| Игроков | 2 |",
                        "| Лимит ходов | 100 |",
                        "| Seed | 42 |",
                        "| Стратегия | random |",
                        "| Средний score | 170.00 |",
                        "| Максимальный score | 300 |",
                        "| Игроков | 2 |",
                        "| Размер поля | 4x4 |");
    }

    @Test
    @DisplayName("simulate берёт размер поля из конфига")
    void simulateUsesBoardSizeFromConfig() {
        CliRunner.Result result =
                CliRunner.run("simulate", "--config", "config/campaign.3x3.json", "--players", "20", "--seed", "42");

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout()).as("%s", result).contains("| Размер поля | 3x3 |");
    }
}
