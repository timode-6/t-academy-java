package academy.cashbackmerge.game;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.support.Boards;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Какие ходы что-то меняют на поле */
@DisplayName("Валидные ходы")
class ValidMovesTest {

    @Test
    @DisplayName("Плитка в углу может уйти только от своих краёв")
    void cornerTileMovesAwayFromItsEdges() {
        Board board = Boards.parse("""
                1,.,.,.
                .,.,.,.
                .,.,.,.
                .,.,.,.""");

        assertThat(MoveEngine.validMoves(board)).containsExactlyInAnyOrder(Direction.DOWN, Direction.RIGHT);
    }

    @Test
    @DisplayName("Валидны только ходы вдоль этой пары, когда полное поле с одной парой")
    void fullBoardWithOnePairMovesAlongIt() {
        Board board = Boards.parse("""
                1,1,2,1
                2,4,1,2
                1,2,4,1
                2,1,2,4""");

        assertThat(MoveEngine.validMoves(board)).containsExactlyInAnyOrder(Direction.LEFT, Direction.RIGHT);
    }

    @Test
    @DisplayName("Если полное поле без одинаковых соседей, то ходить некуда")
    void fullBoardWithoutPairsHasNoMoves() {
        Board board = Boards.parse("""
                1,2,1,2
                2,1,2,1
                1,2,1,2
                2,1,2,1""");

        assertThat(MoveEngine.validMoves(board)).isEmpty();
    }
}
