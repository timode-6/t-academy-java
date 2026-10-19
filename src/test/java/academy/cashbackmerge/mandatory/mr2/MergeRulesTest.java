package academy.cashbackmerge.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.game.Board;
import academy.cashbackmerge.game.Direction;
import academy.cashbackmerge.game.MoveEngine;
import academy.cashbackmerge.support.Boards;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Обязательные тесты: правила слияния плиток. */
@DisplayName("MR2. Слияние плиток")
class MergeRulesTest {

    private static Board boardWithFirstRow(String row) {
        int size = row.split(",").length;
        String emptyRow = String.join(",", Collections.nCopies(size, "."));
        return Boards.parse(row + ("\n" + emptyRow).repeat(size - 1));
    }

    private static Board shift(Board board, Direction direction) {
        return MoveEngine.apply(board, direction).board();
    }

    @ParameterizedTest
    @CsvSource({
        "'1,1,.,.', '2,.,.,.'",
        "'1,1,1,.', '2,1,.,.'",
        "'1,1,1,1', '2,2,.,.'",
        "'2,2,4,4', '4,8,.,.'",
    })
    @DisplayName("Сдвиг влево: {0} -> {1}")
    void rowShiftsLeftAndMerges(String before, String expected) {
        assertThat(shift(boardWithFirstRow(before), Direction.LEFT)).isEqualTo(boardWithFirstRow(expected));
    }

    @Test
    @DisplayName("Одна плитка не сливается дважды за ход: [1,1,2,.] -> [2,2,.,.]")
    void tileDoesNotMergeTwiceInOneMove() {
        assertThat(shift(boardWithFirstRow("1,1,2,."), Direction.LEFT)).isEqualTo(boardWithFirstRow("2,2,.,."));
    }

    @Test
    @DisplayName("Слияние работает во всех четырёх направлениях")
    void mergeWorksInAllDirections() {
        Board row = Boards.parse("""
                2,2,2,.
                .,.,.,.
                .,.,.,.
                .,.,.,.""");
        Board column = Boards.parse("""
                2,.,.,.
                2,.,.,.
                2,.,.,.
                .,.,.,.""");

        assertThat(shift(row, Direction.LEFT)).isEqualTo(Boards.parse("""
                4,2,.,.
                .,.,.,.
                .,.,.,.
                .,.,.,."""));
        assertThat(shift(row, Direction.RIGHT)).isEqualTo(Boards.parse("""
                .,.,2,4
                .,.,.,.
                .,.,.,.
                .,.,.,."""));
        assertThat(shift(column, Direction.UP)).isEqualTo(Boards.parse("""
                4,.,.,.
                2,.,.,.
                .,.,.,.
                .,.,.,."""));
        assertThat(shift(column, Direction.DOWN)).isEqualTo(Boards.parse("""
                .,.,.,.
                .,.,.,.
                2,.,.,.
                4,.,.,."""));
    }
}
