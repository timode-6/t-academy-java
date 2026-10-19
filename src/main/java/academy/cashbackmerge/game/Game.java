package academy.cashbackmerge.game;

import academy.cashbackmerge.config.CampaignConfig;
import java.util.Objects;
import java.util.Random;

/** Правила игры. Состояние неизменяемо и живёт в {@link GameState} */
public final class Game {

    /** Сколько плиток стоит на поле в начале партии. Задание число не фиксирует */
    public static final int INITIAL_TILES = 2;

    private final CampaignConfig config;
    private final TileSpawner spawner;

    public Game(CampaignConfig config) {
        this.config = Objects.requireNonNull(config, "Игру нельзя создать без конфига кампании");
        this.spawner = new TileSpawner(config.spawnRules());
    }

    /** Начальное состояние от переданного генератора, им же дальше ставятся плитки после ходов */
    public GameState newGame(Random random) {
        Objects.requireNonNull(random, "Стартовые плитки не поставить без генератора случайных чисел");
        Board board = Board.empty(config.boardSize());
        for (int i = 0; i < INITIAL_TILES; i++) {
            board = spawner.spawnInto(board, random);
        }
        return GameState.initial(board, config.movesLimit());
    }

    /**
     * Ход в направлении direction. Если ничего не сдвинулось и не слилось, значит состояние прежнее, ход не потратится
     * и плитка не появится
     */
    public MoveResult applyMove(GameState state, Direction direction, Random random) {
        Objects.requireNonNull(state, "Нельзя сделать ход: не передано состояние партии");
        Objects.requireNonNull(random, "Новую плитку не поставить без генератора случайных чисел");
        if (state.isFinished()) {
            throw new IllegalStateException("Партия закончена: лимит ходов " + state.movesLimit() + " исчерпан");
        }

        MoveEngine.BoardShift shift = MoveEngine.apply(state.board(), direction);
        if (shift.board().equals(state.board())) {
            return new MoveResult(state, false);
        }
        Board withNewTile = spawner.spawnInto(shift.board(), random);
        return new MoveResult(state.afterMove(withNewTile, shift.gainedScore()), true);
    }
}
