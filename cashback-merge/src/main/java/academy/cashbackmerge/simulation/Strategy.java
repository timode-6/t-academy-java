package academy.cashbackmerge.simulation;

import academy.cashbackmerge.game.Direction;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import academy.cashbackmerge.game.MoveEngine;
import academy.cashbackmerge.game.MoveResult;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Стратегия как игрок выбирает ход */
public enum Strategy {
    /** Наугад, то бишь каждый из валидных ходов равновероятен */
    RANDOM {
        @Override
        Direction chooseMove(List<Direction> validMoves, Random random) {
            return validMoves.get(random.nextInt(validMoves.size()));
        }
    };

    /** Ход из непустого списка валидных */
    abstract Direction chooseMove(List<Direction> validMoves, Random random);

    /** Доигрывает партию от start: до лимита ходов или раньше, если ходить некуда */
    GameState play(Game game, GameState start, Random random) {
        Objects.requireNonNull(game, "Нельзя играть без правил игры");
        Objects.requireNonNull(start, "Нельзя играть без начального состояния партии");
        Objects.requireNonNull(random, "Нельзя играть без генератора случайных чисел");

        GameState state = start;
        while (!state.isFinished()) {
            List<Direction> moves = MoveEngine.validMoves(state.board());
            if (moves.isEmpty()) {
                break;
            }
            MoveResult result = game.applyMove(state, chooseMove(moves, random), random);
            if (!result.valid()) {
                throw new IllegalStateException("Стратегия " + this + " выбрала ход, который ничего не меняет на поле");
            }
            state = result.state();
        }
        return state;
    }
}
