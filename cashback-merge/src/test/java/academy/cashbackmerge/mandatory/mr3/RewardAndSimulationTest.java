package academy.cashbackmerge.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.game.Board;
import academy.cashbackmerge.game.TileSpawner;
import academy.cashbackmerge.simulation.PlayerResult;
import academy.cashbackmerge.simulation.ReportView;
import academy.cashbackmerge.simulation.SimulationReport;
import academy.cashbackmerge.simulation.Strategy;
import academy.cashbackmerge.support.Boards;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: награды, симуляция и отчёт. */
@DisplayName("MR3. Награды и симуляция")
class RewardAndSimulationTest {

    private static final CampaignConfig CONFIG = config("0.20");

    private static CampaignConfig config(String maxRewardAllowedRate) {
        return new CampaignConfig(
                4,
                100,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                List.of(
                        new RewardTier(2, 0),
                        new RewardTier(4, 50),
                        new RewardTier(8, 150),
                        new RewardTier(16, 500),
                        new RewardTier(32, 2000)),
                32,
                new BigDecimal(maxRewardAllowedRate));
    }

    /* Отчёт по известным итогам партий: из четырёх игроков до 32% дошёл один, доля ровно 0.25 */
    private static SimulationReport reportOf(CampaignConfig config) {
        List<PlayerResult> results = List.of(
                new PlayerResult(8, 150, 40),
                new PlayerResult(16, 500, 96),
                new PlayerResult(16, 500, 120),
                new PlayerResult(32, 2000, 300));
        return new SimulationReport(config, Strategy.RANDOM, 42L, results);
    }

    @Test
    @DisplayName("Максимальная плитка 16% даёт награду соответствующего tier")
    void rewardMatchesHighestTile() {
        Board board = Boards.parse("""
                16,8,.,.
                4,.,.,.
                .,.,.,2
                .,.,1,.""");

        assertThat(board.maxTile()).isEqualTo(16);
        assertThat(CONFIG.rewardFor(board.maxTile())).isEqualTo(500);
    }

    @Test
    @DisplayName("Weighted random учитывает вероятности из конфига")
    void spawnRespectsConfiguredProbabilities() {
        TileSpawner spawner = new TileSpawner(CONFIG.spawnRules());
        Random random = new Random(42);

        Map<Integer, Integer> counts = new TreeMap<>();
        for (int draw = 0; draw < 100_000; draw++) {
            counts.merge(spawner.nextCashback(random), 1, Integer::sum);
        }

        assertThat(counts.keySet()).containsExactly(1, 2);
        assertThat(counts.get(1)).as("ожидается около 85%%").isBetween(84_000, 86_000);
        assertThat(counts.get(2)).as("ожидается около 15%%").isBetween(14_000, 16_000);
    }

    @Test
    @DisplayName("Отчёт содержит распределение максимальных плиток и наград")
    void reportContainsDistributions() {
        String report = ReportView.render(reportOf(CONFIG));

        assertThat(report)
                .contains("| 8% | 1 | 0.2500 |", "| 16% | 2 | 0.5000 |", "| 32% | 1 | 0.2500 |")
                .contains("| 150 | 1 | 0.2500 |", "| 500 | 2 | 0.5000 |", "| 2000 | 1 | 0.2500 |");
    }

    @Test
    @DisplayName("Отчёт содержит долю игроков с максимальной наградой")
    void reportContainsMaxRewardRate() {
        String report = ReportView.render(reportOf(CONFIG));

        assertThat(report)
                .contains("| Игроков с максимальной наградой | 1 из 4 |")
                .contains("| Доля игроков с максимальной наградой | 0.2500 |");
    }

    @Test
    @DisplayName("Статус OK, если actualMaxRewardRate <= maxRewardAllowedRate, иначе FAILED")
    void reportStatusReflectsBusinessConstraint() {
        assertThat(reportOf(config("0.20")).status()).isEqualTo(SimulationReport.Status.FAILED);
        assertThat(reportOf(config("0.25")).status()).as("граница включена").isEqualTo(SimulationReport.Status.OK);
        assertThat(reportOf(config("0.30")).status()).isEqualTo(SimulationReport.Status.OK);
        assertThat(ReportView.render(reportOf(config("0.20")))).contains("| Статус | FAILED |");
    }
}
