package academy.cashbackmerge.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Инварианты состояния партии */
@DisplayName("Состояние партии")
class GameStateTest {

    private static final Board BOARD = Board.empty(4);

    @Test
    @DisplayName("Начальное состояние: ходов не сделано, счёт нулевой")
    void initialStateStartsFromZero() {
        GameState state = GameState.initial(BOARD, 100);

        assertThat(state.board()).isEqualTo(BOARD);
        assertThat(state.movesLimit()).isEqualTo(100);
        assertThat(state.movesUsed()).isZero();
        assertThat(state.score()).isZero();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Лимит ходов должен быть положительным")
    void nonPositiveMovesLimitIsRejected(int movesLimit) {
        assertThatThrownBy(() -> GameState.initial(BOARD, movesLimit))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("movesLimit");
    }

    @ParameterizedTest(name = "сделано {0} при лимите {1}")
    @CsvSource({"-1, 10", "11, 10"})
    @DisplayName("Сделанных ходов не может быть меньше нуля или больше лимита")
    void movesUsedOutsideLimitAreRejected(int movesUsed, int movesLimit) {
        assertThatThrownBy(() -> new GameState(BOARD, movesLimit, movesUsed, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Граница включена: сделано ровно столько ходов, сколько разрешено")
    void movesUsedEqualToLimitIsAllowed() {
        assertThat(new GameState(BOARD, 10, 10, 0).movesUsed()).isEqualTo(10);
    }

    @Test
    @DisplayName("Отрицательный счёт отклоняется")
    void negativeScoreIsRejected() {
        assertThatThrownBy(() -> new GameState(BOARD, 10, 0, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("После хода: поле новое, ход засчитан, счёт вырос на очки за слияния")
    void afterMoveCountsMoveAndScore() {
        Board moved = BOARD.withTile(0, 0, 2);

        GameState next = new GameState(BOARD, 10, 3, 5).afterMove(moved, 4);

        assertThat(next.board()).isEqualTo(moved);
        assertThat(next.movesLimit()).isEqualTo(10);
        assertThat(next.movesUsed()).isEqualTo(4);
        assertThat(next.score()).isEqualTo(9);
    }

    @Test
    @DisplayName("Партия закончена ровно тогда, когда сделаны все ходы лимита")
    void finishedExactlyAtMovesLimit() {
        assertThat(new GameState(BOARD, 10, 9, 0).isFinished()).isFalse();
        assertThat(new GameState(BOARD, 10, 10, 0).isFinished()).isTrue();
    }
}
