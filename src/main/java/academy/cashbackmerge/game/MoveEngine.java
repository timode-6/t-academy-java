package academy.cashbackmerge.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Сдвиг и слияние плиток */
public final class MoveEngine {

    private MoveEngine() {}

    /** Поле после сдвига и очки за слияния */
    public record BoardShift(Board board, long gainedScore) {}

    /** Сдвигает все плитки в сторону direction и сливает одинаковые соседние */
    public static BoardShift apply(Board board, Direction direction) {
        Objects.requireNonNull(board, "Нельзя сделать ход: не передано поле");
        Objects.requireNonNull(direction, "Нельзя сделать ход: не указано направление");

        int size = board.size();
        int[] cells = new int[size * size];
        long gainedScore = 0;
        for (int line = 0; line < size; line++) {
            int[] collapsed = new int[size];
            gainedScore += collapseLine(readLine(board, direction, line), collapsed);
            writeLine(cells, size, direction, line, collapsed);
        }
        return new BoardShift(Board.ofCells(size, cells), gainedScore);
    }

    /** Направления, в которые ход что-то сдвинет или сольёт */
    public static List<Direction> validMoves(Board board) {
        Objects.requireNonNull(board, "Нельзя искать ходы: не передано поле");
        List<Direction> moves = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (!apply(board, direction).board().equals(board)) {
                moves.add(direction);
            }
        }
        return List.copyOf(moves);
    }

    /** Линия поля в порядке движения: первой идёт клетка у края, к которому всё сдвигается */
    private static int[] readLine(Board board, Direction direction, int line) {
        int[] values = new int[board.size()];
        for (int position = 0; position < values.length; position++) {
            Cell cell = cellAt(direction, board.size(), line, position);
            values[position] = board.tileAt(cell.row(), cell.col());
        }
        return values;
    }

    private static void writeLine(int[] cells, int size, Direction direction, int line, int[] values) {
        for (int position = 0; position < size; position++) {
            Cell cell = cellAt(direction, size, line, position);
            cells[Board.index(cell.row(), cell.col(), size)] = values[position];
        }
    }

    /** Клетка поля на месте position в линии line */
    private static Cell cellAt(Direction direction, int size, int line, int position) {
        return switch (direction) {
            case LEFT -> new Cell(line, position);
            case RIGHT -> new Cell(line, size - 1 - position);
            case UP -> new Cell(position, line);
            case DOWN -> new Cell(size - 1 - position, line);
        };
    }

    /** Прижимает плитки линии к началу и сливает равных соседей. После слияния индекс перескакивает через обе плитки */
    private static long collapseLine(int[] line, int[] destination) {
        int[] tiles = new int[line.length];
        int count = 0;
        for (int value : line) {
            if (value != Board.EMPTY) {
                tiles[count++] = value;
            }
        }

        long gainedScore = 0;
        int written = 0;
        int index = 0;
        while (index < count) {
            if (index + 1 < count && tiles[index] == tiles[index + 1]) {
                int merged = Math.multiplyExact(tiles[index], 2);
                destination[written++] = merged;
                gainedScore += merged;
                index += 2;
            } else {
                destination[written++] = tiles[index];
                index++;
            }
        }
        return gainedScore;
    }
}
