package academy.cashbackmerge.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Здесь проверяется перевод вероятностей в веса, границы отрезков и появление плитки на поле */
@DisplayName("Взвешенный выбор плитки")
class TileSpawnerTest {

    private static final int DRAWS = 100_000;

    private static SpawnRule rule(int cashback, String probability) {
        return new SpawnRule(cashback, new BigDecimal(probability));
    }

    private static TileSpawner standard() {
        return new TileSpawner(List.of(rule(1, "0.85"), rule(2, "0.15")));
    }

    /** {@link Random}, который всегда «выбрасывает» одно и то же число: так границы отрезков проверяются точно */
    private static Random alwaysRolls(int roll) {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return roll;
            }
        };
    }

    private static int rollBound(TileSpawner spawner) {
        int[] bound = {0};
        spawner.nextCashback(new Random() {
            @Override
            public int nextInt(int limit) {
                bound[0] = limit;
                return 0;
            }
        });
        return bound[0];
    }

    private static int tileCount(Board board) {
        return board.size() * board.size() - board.emptyCells().size();
    }

    /** Поле, заполненное единицами везде, кроме одной клетки */
    private static Board filledExcept(int size, Cell hole) {
        Board board = Board.empty(size);
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (row != hole.row() || col != hole.col()) {
                    board = board.withTile(row, col, 1);
                }
            }
        }
        return board;
    }

    @Test
    @DisplayName("Вероятности становятся целыми весами: 0.85 и 0.15 - бросок из 100")
    void probabilitiesBecomeIntegerWeights() {
        assertThat(rollBound(standard())).isEqualTo(100);
    }

    @ParameterizedTest(name = "бросок {0} из 100 -> плитка {1}%")
    @CsvSource({"0, 1", "84, 1", "85, 2", "99, 2"})
    @DisplayName("Бросок попадает в свой отрезок: [0, 85) -> 1%, [85, 100) -> 2%")
    void rollLandsInItsBucket(int roll, int expectedCashback) {
        assertThat(standard().nextCashback(alwaysRolls(roll))).isEqualTo(expectedCashback);
    }

    @Test
    @DisplayName("На большой выборке доли плиток совпадают с вероятностями из конфига")
    void frequenciesFollowProbabilities() {
        TileSpawner spawner = standard();
        Random random = new Random(42);

        int ones = 0;
        for (int draw = 0; draw < DRAWS; draw++) {
            if (spawner.nextCashback(random) == 1) {
                ones++;
            }
        }

        assertThat(ones).as("ожидается около 85%% от %d", DRAWS).isBetween(84_000, 86_000);
    }

    @Test
    @DisplayName("Один и тот же seed даёт одну и ту же последовательность плиток")
    void sameSeedGivesSameSequence() {
        TileSpawner spawner = standard();
        Random first = new Random(7);
        Random second = new Random(7);

        List<Integer> fromFirst = new ArrayList<>();
        List<Integer> fromSecond = new ArrayList<>();
        for (int draw = 0; draw < 1_000; draw++) {
            fromFirst.add(spawner.nextCashback(first));
            fromSecond.add(spawner.nextCashback(second));
        }

        assertThat(fromFirst).isEqualTo(fromSecond);
    }

    @Test
    @DisplayName("Вероятности с разным числом знаков приводятся к общему масштабу")
    void mixedScalesShareOneMultiplier() {
        TileSpawner spawner = new TileSpawner(List.of(rule(1, "0.5"), rule(2, "0.25"), rule(4, "0.25")));

        assertThat(rollBound(spawner)).isEqualTo(100);
        assertThat(spawner.nextCashback(alwaysRolls(49))).isEqualTo(1);
        assertThat(spawner.nextCashback(alwaysRolls(50))).isEqualTo(2);
        assertThat(spawner.nextCashback(alwaysRolls(74))).isEqualTo(2);
        assertThat(spawner.nextCashback(alwaysRolls(75))).isEqualTo(4);
    }

    @Test
    @DisplayName("Хвостовые нули не раздувают веса: 0.8500000000 - это те же 0.85")
    void trailingZerosDoNotInflateWeights() {
        TileSpawner spawner = new TileSpawner(List.of(rule(1, "0.8500000000"), rule(2, "0.1500000000")));

        assertThat(rollBound(spawner)).isEqualTo(100);
    }

    @Test
    @DisplayName("Ровно 9 знаков после запятой ещё помещаются в int")
    void nineDigitsStillFit() {
        TileSpawner spawner = new TileSpawner(List.of(rule(1, "0.123456789"), rule(2, "0.876543211")));

        assertThat(rollBound(spawner)).isEqualTo(1_000_000_000);
    }

    @Test
    @DisplayName("Единственное правило с вероятностью 1 даёт всегда одну и ту же плитку")
    void singleCertainRule() {
        TileSpawner spawner = new TileSpawner(List.of(rule(4, "1")));
        Random random = new Random(1);

        Set<Integer> seen = new HashSet<>();
        for (int draw = 0; draw < 100; draw++) {
            seen.add(spawner.nextCashback(random));
        }

        assertThat(rollBound(spawner)).isEqualTo(1);
        assertThat(seen).containsOnly(4);
    }

    @Test
    @DisplayName("Сумма весов, которая не помещается в int, - ошибка, а не молча отрицательная граница")
    void weightOverflowIsRejected() {
        List<SpawnRule> huge = List.of(rule(1, "0.999999999"), rule(2, "0.999999999"), rule(4, "0.999999999"));

        assertThatThrownBy(() -> new TileSpawner(huge)).isInstanceOf(ArithmeticException.class);
    }

    @Test
    @DisplayName("Пустой список правил отклоняется")
    void emptyRulesAreRejected() {
        assertThatThrownBy(() -> new TileSpawner(List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Появляется ровно одна плитка, исходное поле не меняется")
    void spawnAddsExactlyOneTile() {
        Board before = Board.empty(4).withTile(0, 0, 2);

        Board after = standard().spawnInto(before, new Random(3));

        assertThat(tileCount(after)).isEqualTo(2);
        assertThat(before).as("поле неизменяемое").isEqualTo(Board.empty(4).withTile(0, 0, 2));
    }

    @Test
    @DisplayName("Плитка ставится только в пустую клетку")
    void spawnUsesTheOnlyEmptyCell() {
        Cell hole = new Cell(2, 3);

        Board after = standard().spawnInto(filledExcept(4, hole), new Random(5));

        assertThat(after.emptyCells()).isEmpty();
        assertThat(after.tileAt(hole.row(), hole.col())).isIn(1, 2);
    }

    @Test
    @DisplayName("На заполненное поле ставить плитку некуда")
    void fullBoardIsRejected() {
        Cell hole = new Cell(0, 0);
        Board full = filledExcept(4, hole).withTile(hole.row(), hole.col(), 1);

        assertThatThrownBy(() -> standard().spawnInto(full, new Random(1))).isInstanceOf(IllegalStateException.class);
    }
}
