package academy.cashbackmerge.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Неизменяемое поле. Клетка хранит номинал плитки, {@value #EMPTY} означает пустую клетку — номиналы всегда
 * положительны, так что ноль ни с чем не путается.
 *
 * <p>Текстовое представление совпадает с форматом обязательных тестов MR2: клетки в строке разделены запятой, пустая
 * клетка — точка.
 */
public final class Board {

    /** Значение пустой клетки. */
    public static final int EMPTY = 0;

    private static final String EMPTY_CELL = ".";
    private static final String CELL_SEPARATOR = ",";
    private static final String ROW_SEPARATOR = "\n";

    private final int size;
    private final int[] cells;

    private Board(int size, int[] cells) {
        this.size = size;
        this.cells = cells;
    }

    /** Пустое поле {@code size x size}. */
    public static Board empty(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Размер поля должен быть положительным, получено " + size);
        }
        return new Board(size, new int[size * size]);
    }

    /**
     * Разбирает поле из текста вида {@code "1,1,.,."}, строки разделены переводом строки. Обратна {@link #toText()}.
     */
    public static Board parse(String text) {
        Objects.requireNonNull(text, "text");
        String[] rows = text.strip().split(ROW_SEPARATOR);
        int size = rows.length;
        int[] cells = new int[size * size];
        for (int row = 0; row < size; row++) {
            String[] values = rows[row].strip().split(CELL_SEPARATOR);
            if (values.length != size) {
                throw new IllegalArgumentException(
                        "Строка " + row + " содержит " + values.length + " клеток вместо " + size);
            }
            for (int col = 0; col < size; col++) {
                cells[row * size + col] = parseCell(values[col].strip());
            }
        }
        return new Board(size, cells);
    }

    private static int parseCell(String value) {
        if (EMPTY_CELL.equals(value)) {
            return EMPTY;
        }
        int cashback = Integer.parseInt(value);
        if (cashback <= 0) {
            throw new IllegalArgumentException("Номинал плитки должен быть положительным, получено " + cashback);
        }
        return cashback;
    }

    /** Длина стороны поля. */
    public int size() {
        return size;
    }

    /** Номинал плитки в клетке или {@value #EMPTY}, если клетка пуста. */
    public int tileAt(int row, int col) {
        requireInBounds(row, col);
        return cells[row * size + col];
    }

    /** Пуста ли клетка. */
    public boolean isEmpty(int row, int col) {
        return tileAt(row, col) == EMPTY;
    }

    /** Новое поле с плиткой в указанной клетке. Исходное поле не меняется. */
    public Board withTile(int row, int col, int cashback) {
        requireInBounds(row, col);
        if (cashback < EMPTY) {
            throw new IllegalArgumentException("Номинал плитки не может быть отрицательным, получено " + cashback);
        }
        int[] copy = cells.clone();
        copy[row * size + col] = cashback;
        return new Board(size, copy);
    }

    /** Пустые клетки в порядке обхода слева направо, сверху вниз. */
    public List<Cell> emptyCells() {
        List<Cell> result = new ArrayList<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (cells[row * size + col] == EMPTY) {
                    result.add(new Cell(row, col));
                }
            }
        }
        return List.copyOf(result);
    }

    /** Максимальный номинал на поле или {@value #EMPTY}, если поле пусто. */
    public int maxTile() {
        int max = EMPTY;
        for (int cell : cells) {
            max = Math.max(max, cell);
        }
        return max;
    }

    /** Сумма номиналов всех плиток. Сдвиг её не меняет, слияние — удваивает слитую пару. */
    public long tileSum() {
        long sum = 0;
        for (int cell : cells) {
            sum += cell;
        }
        return sum;
    }

    /** Текстовое представление поля. */
    public String toText() {
        StringBuilder text = new StringBuilder();
        for (int row = 0; row < size; row++) {
            if (row > 0) {
                text.append(ROW_SEPARATOR);
            }
            for (int col = 0; col < size; col++) {
                if (col > 0) {
                    text.append(CELL_SEPARATOR);
                }
                int cell = cells[row * size + col];
                text.append(cell == EMPTY ? EMPTY_CELL : Integer.toString(cell));
            }
        }
        return text.toString();
    }

    private void requireInBounds(int row, int col) {
        if (row < 0 || row >= size || col < 0 || col >= size) {
            throw new IndexOutOfBoundsException("Клетка (" + row + ", " + col + ") вне поля " + size + "x" + size);
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Board board && size == board.size && Arrays.equals(cells, board.cells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(size, Arrays.hashCode(cells));
    }

    @Override
    public String toString() {
        return toText();
    }
}
