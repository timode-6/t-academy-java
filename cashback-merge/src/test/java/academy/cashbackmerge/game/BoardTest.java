package academy.cashbackmerge.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/* Тест поля на неизменяемость, одна плитка на клетку, границы, сравнение по содержимому и тексовый ввод */
@DisplayName("Поле")
class BoardTest {

    @Test
    @DisplayName("Новое поле пустое")
    void newBoardIsEmpty() {
        Board board = Board.empty(3);

        assertThat(board.size()).isEqualTo(3);
        assertThat(board.emptyCells()).hasSize(9);
        assertThat(board.tileAt(2, 2)).isEqualTo(Board.EMPTY);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Поле без клеток не создаётся")
    void nonPositiveSizeIsRejected(int size) {
        assertThatThrownBy(() -> Board.empty(size)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest(name = "клетка ({0}, {1}) вне поля 4x4")
    @CsvSource({"-1, 0", "0, -1", "4, 0", "0, 4"})
    @DisplayName("Координаты за границей поля отклоняются и при чтении, и при записи")
    void coordinatesOutsideBoardAreRejected(int row, int col) {
        Board board = Board.empty(4);

        assertThatThrownBy(() -> board.tileAt(row, col)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> board.withTile(row, col, 1)).isInstanceOf(IndexOutOfBoundsException.class);
    }

    @Test
    @DisplayName("Отрицательный номинал на поле не ставится")
    void negativeCashbackIsRejected() {
        assertThatThrownBy(() -> Board.empty(4).withTile(0, 0, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("В клетке одна плитка: повторная запись заменяет номинал, а не добавляет плитку")
    void oneTilePerCell() {
        Board board = Board.empty(4).withTile(0, 0, 1).withTile(0, 0, 2);

        assertThat(board.tileAt(0, 0)).isEqualTo(2);
        assertThat(board.emptyCells()).hasSize(15);
    }

    @Test
    @DisplayName("withTile возвращает новое поле, исходное не меняется")
    void withTileLeavesOriginalUntouched() {
        Board original = Board.empty(4);

        Board changed = original.withTile(1, 2, 4);

        assertThat(changed.tileAt(1, 2)).isEqualTo(4);
        assertThat(original.tileAt(1, 2)).isEqualTo(Board.EMPTY);
    }

    @Test
    @DisplayName("Поля с одинаковыми плитками равны, в каком бы порядке их ни ставили")
    void boardsAreComparedByContent() {
        Board first = Board.empty(4).withTile(0, 0, 1).withTile(3, 3, 2);
        Board second = Board.empty(4).withTile(3, 3, 2).withTile(0, 0, 1);

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
        assertThat(first).isNotEqualTo(first.withTile(1, 1, 1));
    }

    @Test
    @DisplayName("Пустые клетки перечисляются слева направо, сверху вниз")
    void emptyCellsGoInReadingOrder() {
        Board board = Board.empty(2).withTile(0, 1, 1);

        assertThat(board.emptyCells()).containsExactly(new Cell(0, 0), new Cell(1, 0), new Cell(1, 1));
    }

    @Test
    @DisplayName("Текстовый вывод: клетки через запятую, пустая клетка это точка, строки с новой строки")
    void textFormat() {
        Board board = Board.empty(3).withTile(0, 0, 1).withTile(1, 2, 16);

        assertThat(board.toText()).isEqualTo("1,.,.\n.,.,16\n.,.,.");
    }

    @Test
    @DisplayName("Максимальная плитка имеет самый большой номинал, на пустом поле ноль")
    void maxTileIsTheLargestTile() {
        Board board = Board.empty(3).withTile(0, 0, 4).withTile(1, 1, 2).withTile(2, 2, 16);

        assertThat(board.maxTile()).isEqualTo(16);
        assertThat(Board.empty(3).maxTile()).isEqualTo(Board.EMPTY);
    }
}
