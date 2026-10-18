package academy.cashbackmerge.support;

import academy.cashbackmerge.game.Board;

/** Поля для тестов, записанные текстом в формате {@link Board#toText()} */
public final class Boards {

    private static final String EMPTY_CELL = ".";

    private Boards() {}

    public static Board parse(String text) {
        String[] rows = text.strip().split("\n");
        Board board = Board.empty(rows.length);
        for (int row = 0; row < rows.length; row++) {
            String[] cells = rows[row].strip().split(",");
            if (cells.length != rows.length) {
                throw new IllegalArgumentException("Поле должно быть квадратным: в строке " + (row + 1) + " клеток "
                        + cells.length + ", а строк " + rows.length);
            }
            for (int col = 0; col < cells.length; col++) {
                String cell = cells[col].strip();
                if (!cell.equals(EMPTY_CELL)) {
                    board = board.withTile(row, col, Integer.parseInt(cell));
                }
            }
        }
        return board;
    }
}
