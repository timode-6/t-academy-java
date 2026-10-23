package academy.cashbackmerge.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.game.Board;
import academy.cashbackmerge.game.Direction;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import academy.cashbackmerge.game.MoveResult;
import academy.cashbackmerge.support.Boards;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: движок ходов — что считается ходом и что после него происходит. */
@DisplayName("MR2. Движок ходов")
class MoveEngineTest {

    private static final long SEED = 42L;
    private static final int MOVES_LIMIT = 10;

    private static final Game GAME = new Game(new CampaignConfig(
            4,
            MOVES_LIMIT,
            List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
            List.of(new RewardTier(2, 0), new RewardTier(32, 2000)),
            32,
            new BigDecimal("0.20")));

    private static GameState stateWith(String board) {
        return GameState.initial(Boards.parse(board), MOVES_LIMIT);
    }

    private static int tileCount(Board board) {
        return board.size() * board.size() - board.emptyCells().size();
    }

    /* Первый валидный ход из четырёх направлений */
    private static GameState anyValidMove(GameState state, Random random) {
        for (Direction direction : Direction.values()) {
            MoveResult result = GAME.applyMove(state, direction, random);
            if (result.valid()) {
                return result.state();
            }
        }
        throw new AssertionError("На поле нет валидного хода:\n" + state.board().toText());
    }

    @Test
    @DisplayName("Невалидный ход не меняет поле, не тратит ход и не создаёт плитку")
    void invalidMoveChangesNothing() {
        GameState state = stateWith("""
                1,.,.,.
                2,.,.,.
                .,.,.,.
                .,.,.,.""");

        MoveResult result = GAME.applyMove(state, Direction.LEFT, new Random(SEED));

        assertThat(result.valid()).isFalse();
        assertThat(result.state()).as("поле, ходы и счёт те же").isEqualTo(state);
    }

    @Test
    @DisplayName("После валидного хода появляется ровно одна новая плитка")
    void validMoveSpawnsExactlyOneTile() {
        GameState state = stateWith("""
                1,.,.,.
                .,.,.,.
                .,.,.,.
                .,.,.,.""");

        MoveResult result = GAME.applyMove(state, Direction.RIGHT, new Random(SEED));

        assertThat(result.valid()).isTrue();
        assertThat(result.state().board().tileAt(0, 3)).as("сдвинутая плитка").isEqualTo(1);
        assertThat(tileCount(result.state().board()))
                .as("сдвинутая плитка и одна новая")
                .isEqualTo(2);
        assertThat(result.state().movesUsed()).isEqualTo(1);
    }

    @Test
    @DisplayName("После N валидных ходов игра завершена")
    void gameEndsAfterMovesLimit() {
        Random random = new Random(SEED);
        GameState state = GAME.newGame(random);

        for (int move = 0; move < MOVES_LIMIT; move++) {
            assertThat(state.isFinished()).as("сделано ходов: %d", move).isFalse();
            state = anyValidMove(state, random);
        }

        GameState finished = state;
        assertThat(finished.isFinished()).isTrue();
        assertThat(finished.movesUsed()).isEqualTo(MOVES_LIMIT);
        assertThatThrownBy(() -> GAME.applyMove(finished, Direction.LEFT, random))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Достижение плитки 32% не заканчивает игру — доигрываем до лимита ходов")
    void reachingMaxTileDoesNotEndGame() {
        Random random = new Random(SEED);
        GameState state = stateWith("""
                16,16,.,.
                .,.,.,.
                .,.,.,.
                .,.,.,.""");

        GameState reached = GAME.applyMove(state, Direction.LEFT, random).state();

        assertThat(reached.board().tileAt(0, 0)).isEqualTo(32);
        assertThat(reached.isFinished()).isFalse();
        assertThat(anyValidMove(reached, random).movesUsed())
                .as("партия продолжается")
                .isEqualTo(2);
    }

    @Test
    @DisplayName("Score считается по правилам и растёт только при слияниях")
    void scoreIsCalculatedOnMerges() {
        Random random = new Random(SEED);
        GameState merging = stateWith("""
                1,1,2,2
                .,.,.,.
                .,.,.,.
                .,.,.,.""");
        GameState sliding = stateWith("""
                1,.,.,.
                .,.,.,.
                .,.,.,.
                .,.,.,.""");

        GameState merged = GAME.applyMove(merging, Direction.LEFT, random).state();
        GameState slid = GAME.applyMove(sliding, Direction.RIGHT, random).state();

        assertThat(merged.score()).as("1+1 даёт 2, 2+2 даёт 4").isEqualTo(6);
        assertThat(slid.movesUsed()).isEqualTo(1);
        assertThat(slid.score()).as("сдвиг без слияния очков не даёт").isZero();
    }
}
