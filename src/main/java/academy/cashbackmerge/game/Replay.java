package academy.cashbackmerge.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Партия, восстановленная по seed и списку ходов */
public record Replay(GameState start, List<Replay.Step> steps) {

    /** Ход из списка и что из него вышло */
    public record Step(Direction direction, MoveResult result) {}

    public Replay {
        Objects.requireNonNull(start, "Replay не собрать без начального состояния партии");
        steps = List.copyOf(steps);
    }

    /** Играет ходы по порядку от поля, которое даёт seed. Невалидный ход тоже попадет в replay */
    public static Replay of(Game game, long seed, List<Direction> moves) {
        Objects.requireNonNull(game, "Replay не собрать без правил игры");
        Objects.requireNonNull(moves, "Replay не собрать без списка ходов");

        Random random = new Random(seed);
        GameState start = game.newGame(random);
        GameState state = start;
        List<Step> steps = new ArrayList<>(moves.size());
        for (Direction direction : moves) {
            if (state.isFinished()) {
                throw new IllegalArgumentException("В списке больше ходов, чем позволяет лимит " + state.movesLimit()
                        + ": партия закончилась после хода номер " + steps.size());
            }
            MoveResult result = game.applyMove(state, direction, random);
            steps.add(new Step(direction, result));
            state = result.state();
        }
        return new Replay(start, steps);
    }

    /** Состояние после последнего хода, а если ходов нет, то начальное */
    public GameState end() {
        return steps.isEmpty() ? start : steps.getLast().result().state();
    }
}
