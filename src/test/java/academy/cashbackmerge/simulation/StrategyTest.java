package academy.cashbackmerge.simulation;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.game.Direction;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import academy.cashbackmerge.support.Boards;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Каким образом стратегия выбирает ходы и доигрывает партию */
@DisplayName("Стратегия игрока")
class StrategyTest {

    private static final int MOVES_LIMIT = 10;

    private static final Game GAME = new Game(new CampaignConfig(
            4,
            MOVES_LIMIT,
            List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
            List.of(new RewardTier(2, 0), new RewardTier(32, 2000)),
            32,
            new BigDecimal("0.20")));

    @Test
    @DisplayName("Random выбирает только из валидных ходов и каждый из них рано или поздно выпадает")
    void randomPicksOnlyValidMovesAndEachOfThem() {
        List<Direction> validMoves = List.of(Direction.UP, Direction.LEFT);
        Random random = new Random(42);

        Set<Direction> picked = EnumSet.noneOf(Direction.class);
        for (int i = 0; i < 100; i++) {
            picked.add(Strategy.RANDOM.chooseMove(validMoves, random));
        }

        assertThat(picked).containsExactlyInAnyOrderElementsOf(validMoves);
    }

    @Test
    @DisplayName("Партия идёт до лимита ходов, пока есть куда ходить")
    void playsUntilMovesLimit() {
        Random random = new Random(42);

        GameState end = Strategy.RANDOM.play(GAME, GAME.newGame(random), random);

        assertThat(end.isFinished()).isTrue();
        assertThat(end.movesUsed()).isEqualTo(MOVES_LIMIT);
    }

    @Test
    @DisplayName("Если ходить некуда, партия заканчивается раньше лимита")
    void stuckBoardEndsGameEarly() {
        GameState stuck = GameState.initial(Boards.parse("""
                        1,2,1,2
                        2,1,2,1
                        1,2,1,2
                        2,1,2,1"""), MOVES_LIMIT);

        GameState end = Strategy.RANDOM.play(GAME, stuck, new Random(42));

        assertThat(end).isEqualTo(stuck);
        assertThat(end.isFinished()).as("лимит не исчерпан, но ходов нет").isFalse();
    }
}
