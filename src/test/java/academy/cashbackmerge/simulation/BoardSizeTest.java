package academy.cashbackmerge.simulation;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.game.Board;
import academy.cashbackmerge.game.Direction;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import academy.cashbackmerge.game.MoveEngine;
import academy.cashbackmerge.support.Boards;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Бонус: размер поля из конфига. Ходы, партия и симуляция работают не только на 4x4 */
@DisplayName("Размер поля из конфига")
class BoardSizeTest {

    private static final long SEED = 42L;
    private static final int PLAYERS = 200;

    private static CampaignConfig config(int boardSize) {
        return new CampaignConfig(
                boardSize,
                100,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                List.of(new RewardTier(2, 0), new RewardTier(32, 2000)),
                32,
                new BigDecimal("0.20"));
    }

    @Test
    @DisplayName("На поле 5x5 плитки доезжают до дальнего края и сливаются")
    void tilesReachFarEdgeOnLargerBoard() {
        Board board = Boards.parse("""
                1,1,.,2,2
                .,.,.,.,.
                .,.,.,.,.
                .,.,.,.,.
                4,.,.,.,.""");

        assertThat(MoveEngine.apply(board, Direction.RIGHT).board()).isEqualTo(Boards.parse("""
                .,.,.,2,4
                .,.,.,.,.
                .,.,.,.,.
                .,.,.,.,.
                .,.,.,.,4"""));
        assertThat(MoveEngine.apply(board, Direction.DOWN).board()).isEqualTo(Boards.parse("""
                .,.,.,.,.
                .,.,.,.,.
                .,.,.,.,.
                1,.,.,.,.
                4,1,.,2,2"""));
    }

    @ParameterizedTest(name = "поле {0}x{0}")
    @ValueSource(ints = {2, 3, 5, 16})
    @DisplayName("Партия доигрывается до конца на поле любого допустимого размера")
    void gameIsPlayedOnConfiguredSize(int boardSize) {
        Game game = new Game(config(boardSize));
        Random random = new Random(SEED);

        GameState end = Strategy.RANDOM.play(game, game.newGame(random), random);

        assertThat(end.board().size()).isEqualTo(boardSize);
        assertThat(end.isFinished() || MoveEngine.validMoves(end.board()).isEmpty())
                .as(
                        "партия кончилась по лимиту ходов или потому, что ходить некуда:%n%s",
                        end.board().toText())
                .isTrue();
    }

    @Test
    @DisplayName("Симуляция идёт на поле из конфига: на 3x3 максимальную награду получают реже, чем на 5x5")
    void simulationUsesConfiguredSize() {
        assertThat(maxRewardPlayers(3)).isLessThan(maxRewardPlayers(5));
    }

    private static long maxRewardPlayers(int boardSize) {
        CampaignConfig config = config(boardSize);
        List<PlayerResult> results = Simulation.run(config, Strategy.RANDOM, PLAYERS, SEED);
        return new SimulationReport(config, Strategy.RANDOM, SEED, results).maxRewardPlayers();
    }
}
