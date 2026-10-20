package academy.cashbackmerge.simulation;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Что попадает в Markdown-отчёт */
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
    @DisplayName("В шапке отчёта: игроки, лимит ходов, seed, стратегия и score")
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
                        "| Максимальный score | 300 |");
    }
}
