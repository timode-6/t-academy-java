package academy.cashbackmerge.game;

import java.util.Objects;

/** Состояние партии */
public record GameState(Board board, int movesLimit, int movesUsed, long score) {

    public GameState {
        Objects.requireNonNull(board, "Состояние партии не может быть без поля");
        if (movesLimit <= 0) {
            throw new IllegalArgumentException("movesLimit должен быть положительным, получено " + movesLimit);
        }
        if (movesUsed < 0 || movesUsed > movesLimit) {
            throw new IllegalArgumentException(
                    "Сделано ходов: " + movesUsed + ", лимит: " + movesLimit + " — значение вне диапазона");
        }
        if (score < 0) {
            throw new IllegalArgumentException("Счёт не может быть отрицательным, получено " + score);
        }
    }

    public static GameState initial(Board board, int movesLimit) {
        return new GameState(board, movesLimit, 0, 0);
    }
}
