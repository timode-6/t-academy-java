package academy.cashbackmerge.simulation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Что симуляция возвращает и от чего это зависит */
@DisplayName("Симуляция")
class SimulationTest {

    private static final long SEED = 42L;
    private static final int PLAYERS = 50;

    private static final CampaignConfig CONFIG = new CampaignConfig(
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
            new BigDecimal("0.20"));

    @Test
    @DisplayName("Каждый игрок играет одну партию и партии у игроков разные")
    void onePlayerOneDistinctGame() {
        List<PlayerResult> results = Simulation.run(CONFIG, Strategy.RANDOM, PLAYERS, SEED);

        assertThat(results).hasSize(PLAYERS);
        assertThat(Set.copyOf(results)).as("у всех игроков одинаковый итог").hasSizeGreaterThan(1);
    }

    @Test
    @DisplayName("Одинаковый seed даёт одинаковые результаты, иной seed другие результаты")
    void seedDeterminesResults() {
        List<PlayerResult> first = Simulation.run(CONFIG, Strategy.RANDOM, PLAYERS, SEED);

        assertThat(Simulation.run(CONFIG, Strategy.RANDOM, PLAYERS, SEED)).isEqualTo(first);
        assertThat(Simulation.run(CONFIG, Strategy.RANDOM, PLAYERS, SEED + 1)).isNotEqualTo(first);
    }

    @Test
    @DisplayName("Награда игрока считается по его максимальной плитке")
    void rewardFollowsMaxTile() {
        for (PlayerResult result : Simulation.run(CONFIG, Strategy.RANDOM, PLAYERS, SEED)) {
            assertThat(result.reward()).as("%s", result).isEqualTo(CONFIG.rewardFor(result.maxTile()));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Число игроков должно быть положительным")
    void nonPositivePlayersAreRejected(int players) {
        assertThatThrownBy(() -> Simulation.run(CONFIG, Strategy.RANDOM, players, SEED))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Число игроков");
    }
}
