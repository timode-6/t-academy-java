package academy.cashbackmerge.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.simulation.ReportView;
import academy.cashbackmerge.simulation.Simulation;
import academy.cashbackmerge.simulation.SimulationReport;
import academy.cashbackmerge.simulation.Strategy;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: воспроизводимость по seed. */
@DisplayName("MR1. Воспроизводимость по seed")
class SeedTest {

    private static final long FIXED_SEED = 42L;
    private static final int SEEDS_TO_TRY = 20;
    private static final int PLAYERS = 200;

    private static CampaignConfig config() {
        return new CampaignConfig(
                4,
                100,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                List.of(new RewardTier(2, 0), new RewardTier(32, 2000)),
                32,
                new BigDecimal("0.20"));
    }

    private static Game game() {
        return new Game(config());
    }

    /* Md-отчёт симуляции, который увидит человек */
    private static String simulationReport(long seed) {
        CampaignConfig config = config();
        return ReportView.render(new SimulationReport(
                config, Strategy.RANDOM, seed, Simulation.run(config, Strategy.RANDOM, PLAYERS, seed)));
    }

    @Test
    @DisplayName("Одинаковый конфиг и seed дают одинаковое начальное поле")
    void sameConfigAndSeedProduceSameInitialBoard() {
        Game game = game();

        assertThat(game.newGame(new Random(FIXED_SEED)).board())
                .as("один и тот же seed обязан давать одно и то же поле")
                .isEqualTo(game.newGame(new Random(FIXED_SEED)).board());

        Set<String> boards = new HashSet<>();
        for (long seed = 0; seed < SEEDS_TO_TRY; seed++) {
            boards.add(game.newGame(new Random(seed)).board().toText());
        }
        assertThat(boards)
                .as("%d разных seed'ов дали одно и то же поле — seed до выбора клеток не доходит", SEEDS_TO_TRY)
                .hasSizeGreaterThan(1);
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и стратегия дают одинаковый отчёт симуляции")
    void sameInputsProduceSameSimulationReport() {
        assertThat(simulationReport(FIXED_SEED))
                .as("два запуска с одними входными данными")
                .isEqualTo(simulationReport(FIXED_SEED));
    }
}
