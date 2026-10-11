package academy.cashbackmerge.game;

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

        Board result = board;
        long gainedScore = 0;
        for (int line = 0; line < board.size(); line++) {
            int[] collapsed = new int[board.size()];
            gainedScore += collapseLine(readLine(board, direction, line), collapsed);
            result = writeLine(result, direction, line, collapsed);
        }
        return new BoardShift(result, gainedScore);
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

    private static Board writeLine(Board board, Direction direction, int line, int[] values) {
        Board result = board;
        for (int position = 0; position < values.length; position++) {
            Cell cell = cellAt(direction, board.size(), line, position);
            result = result.withTile(cell.row(), cell.col(), values[position]);
        }
        return result;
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
