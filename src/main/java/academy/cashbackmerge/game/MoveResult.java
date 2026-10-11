package academy.cashbackmerge.game;

import java.util.Objects;

/** Итог хода. Невалидный ход ничего не сдвинул и не слил */
public record MoveResult(GameState state, boolean valid) {

    public MoveResult {
        Objects.requireNonNull(state, "Итог хода не может быть без состояния партии");
    }
}
