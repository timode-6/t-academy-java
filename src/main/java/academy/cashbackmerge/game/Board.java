package academy.cashbackmerge.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Неизменяемое поле. Клетка хранит номинал плитки, {@value #EMPTY} означает пустую клетку — номиналы всегда
 * положительны, так что ноль ни с чем не путается.
 *
 * <p>Текстовое представление: клетки в строке разделены запятой, пустая клетка — точка.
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
        return new Board(size, new int[Math.multiplyExact(size, size)]);
    }

    /** Длина стороны поля. */
    public int size() {
        return size;
    }

    /** Номинал плитки в клетке или {@value #EMPTY}, если клетка пуста. */
    public int tileAt(int row, int col) {
        requireInBounds(row, col);
        return cells[index(row, col, size)];
    }

    /** Новое поле с плиткой в указанной клетке. Исходное поле не меняется. */
    public Board withTile(int row, int col, int cashback) {
        requireInBounds(row, col);
        if (cashback < EMPTY) {
            throw new IllegalArgumentException("Номинал плитки не может быть отрицательным, получено " + cashback);
        }
        int[] copy = cells.clone();
        copy[index(row, col, size)] = cashback;
        return new Board(size, copy);
    }

    /** Пустые клетки в порядке обхода слева направо, сверху вниз. */
    public List<Cell> emptyCells() {
        List<Cell> result = new ArrayList<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (cells[index(row, col, size)] == EMPTY) {
                    result.add(new Cell(row, col));
                }
            }
        }
        return List.copyOf(result);
    }

    /** Поле из готового массива клеток без копирования */
    static Board ofCells(int size, int[] cells) {
        return new Board(size, cells);
    }

    /** Номинал самой большой плитки, на пустом поле {@value #EMPTY} */
    public int maxTile() {
        int max = EMPTY;
        for (int cell : cells) {
            max = Math.max(max, cell);
        }
        return max;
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
                int cell = cells[index(row, col, size)];
                text.append(cell == EMPTY ? EMPTY_CELL : Integer.toString(cell));
            }
        }
        return text.toString();
    }

    /** Позиция клетки в плоском массиве */
    static int index(int row, int col, int size) {
        return row * size + col;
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
