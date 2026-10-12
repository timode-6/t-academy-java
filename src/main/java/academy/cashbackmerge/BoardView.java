package academy.cashbackmerge;

import academy.cashbackmerge.game.Board;

/** Вид доски для более читаемого отображения в консоли */
final class BoardView {

    private static final String BORDER_CELL = "------";
    private static final String EMPTY_CELL = "  .   ";

    private BoardView() {}

    static String render(Board board) {
        String border = "+" + (BORDER_CELL + "+").repeat(board.size());
        StringBuilder table = new StringBuilder(border);

        for (int row = 0; row < board.size(); row++) {
            table.append('\n').append('|');
            for (int col = 0; col < board.size(); col++) {
                int tile = board.tileAt(row, col);
                table.append(tile == Board.EMPTY ? EMPTY_CELL : "%5s ".formatted(tile + "%"))
                        .append('|');
            }
            table.append('\n').append(border);
        }
        return table.toString();
    }
}
