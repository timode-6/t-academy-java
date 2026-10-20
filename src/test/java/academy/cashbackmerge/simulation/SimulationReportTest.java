package academy.cashbackmerge.simulation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Как отчёт считает распределения, score и статус по известным итогам партий */
@DisplayName("Отчёт симуляции")
class SimulationReportTest {

    private static final PlayerResult REACHED_32 = new PlayerResult(32, 2000, 300);
    private static final PlayerResult STOPPED_AT_8 = new PlayerResult(8, 150, 40);

    private static CampaignConfig config(String maxRewardAllowedRate) {
        return new CampaignConfig(
                4,
                100,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                List.of(new RewardTier(8, 150), new RewardTier(16, 500), new RewardTier(32, 2000)),
                32,
                new BigDecimal(maxRewardAllowedRate));
    }

    private static SimulationReport report(String maxRewardAllowedRate, PlayerResult... results) {
        return new SimulationReport(config(maxRewardAllowedRate), Strategy.RANDOM, 42L, List.of(results));
    }

    @Test
    @DisplayName("Распределения считаются по каждому значению и идут по возрастанию")
    void distributionsAreCountedAndSorted() {
        SimulationReport report = report("0.20", REACHED_32, STOPPED_AT_8, REACHED_32);

        assertThat(report.maxTileCounts()).isEqualTo(Map.of(8, 1L, 32, 2L));
        assertThat(List.copyOf(report.maxTileCounts().keySet())).containsExactly(8, 32);
        assertThat(report.rewardCounts()).isEqualTo(Map.of(150L, 1L, 2000L, 2L));
    }

    @Test
    @DisplayName("Средний score округляется до сотых, максимальный берётся как есть")
    void averageAndMaxScore() {
        SimulationReport report = report(
                "0.20", new PlayerResult(8, 150, 10), new PlayerResult(8, 150, 20), new PlayerResult(16, 500, 170));

        assertThat(report.averageScore()).as("200 / 3 = 66.666...").isEqualTo(new BigDecimal("66.67"));
        assertThat(report.maxScore()).isEqualTo(170);
    }

    @Test
    @DisplayName("Максимальную награду получают все, кто дошёл до maxRewardCashback, и те, кто выше")
    void maxRewardIncludesTilesAbove() {
        SimulationReport report = report("0.20", STOPPED_AT_8, REACHED_32, new PlayerResult(64, 2000, 700));

        assertThat(report.maxRewardPlayers()).isEqualTo(2);
    }

    @Test
    @DisplayName("Статус считается точно, а не по округлённой доле")
    void statusIsExactNotRounded() {
        // один из трёх: настоящая доля 0.3333..., в отчёте она будет показана как 0.3333
        assertThat(report("0.3333", REACHED_32, STOPPED_AT_8, STOPPED_AT_8).maxRewardRate())
                .isEqualTo(new BigDecimal("0.3333"));
        assertThat(report("0.3333", REACHED_32, STOPPED_AT_8, STOPPED_AT_8).status())
                .isEqualTo(SimulationReport.Status.FAILED);
        assertThat(report("0.3334", REACHED_32, STOPPED_AT_8, STOPPED_AT_8).status())
                .isEqualTo(SimulationReport.Status.OK);
    }

    @Test
    @DisplayName("Отчёт без партий не собрать")
    void emptyResultsAreRejected() {
        assertThatThrownBy(() -> report("0.20")).isInstanceOf(IllegalArgumentException.class);
    }
}
