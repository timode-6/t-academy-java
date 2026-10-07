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
        this.config = Objects.requireNonNull(config, "config");
        this.spawner = new TileSpawner(config.spawnRules());
    }

    /** Начальное состояние по seed. Одинаковый конфиг и seed дают одинаковое поле */
    public GameState newGame(long seed) {
        return newGame(new Random(seed));
    }

    /** Начальное состояние от переданного генератора - им же дальше ставятся плитки после ходов */
    public GameState newGame(Random random) {
        Objects.requireNonNull(random, "random");
        Board board = Board.empty(config.boardSize());
        for (int i = 0; i < INITIAL_TILES; i++) {
            board = spawner.spawnInto(board, random);
        }
        return GameState.initial(board, config.movesLimit());
    }

    /** Конфигурация кампании, по которой играется партия */
    public CampaignConfig config() {
        return config;
    }

    /** Генератор новых плиток */
    public TileSpawner spawner() {
        return spawner;
    }
}
