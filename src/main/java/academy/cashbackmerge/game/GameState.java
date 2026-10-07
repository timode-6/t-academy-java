package academy.cashbackmerge.game;

import java.util.Objects;

/** Состояние партии */
public record GameState(Board board, int movesLimit, int movesUsed, long score) {

    public GameState {
        Objects.requireNonNull(board, "board");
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

    /** Начальное состояние: ходов не сделано, счёт нулевой. */
    public static GameState initial(Board board, int movesLimit) {
        return new GameState(board, movesLimit, 0, 0);
    }

    /** Сколько ходов осталось */
    public int movesLeft() {
        return movesLimit - movesUsed;
    }

    /** Закончена ли партия. Партия идёт до исчерпания лимита */
    public boolean isFinished() {
        return movesUsed >= movesLimit;
    }

    /** Максимальная собранная плитка. По ней начисляется награда */
    public int maxTile() {
        return board.maxTile();
    }

    /**
     * Состояние после изменившего поле хода: поле заменяется, счётчик растёт на единицу, счёт увеличивается на очки за
     * слияния.
     *
     * @throws IllegalStateException если лимит ходов уже исчерпан
     */
    public GameState afterMove(Board newBoard, long gainedScore) {
        if (isFinished()) {
            throw new IllegalStateException("Лимит ходов исчерпан: сделано " + movesUsed + " из " + movesLimit);
        }
        if (gainedScore < 0) {
            throw new IllegalArgumentException("Очки за ход не могут быть отрицательными, получено " + gainedScore);
        }
        return new GameState(newBoard, movesLimit, movesUsed + 1, score + gainedScore);
    }
}
