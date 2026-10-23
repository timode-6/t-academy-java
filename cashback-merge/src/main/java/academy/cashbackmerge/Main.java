package academy.cashbackmerge;

import academy.cashbackmerge.config.ConfigLoader;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в Cashback Merge. */
public final class Main {

    static final int EXIT_FAILURE = 2;

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final String DEFAULT_CONFIG = "config/campaign.example.json";

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));
        try {
            run(args);
        } catch (IllegalArgumentException | UncheckedIOException e) {
            // одна понятная строка вместо стектрейса.
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(EXIT_FAILURE);
        }
    }

    private static void run(String[] args) {
        Path configPath = Path.of(DEFAULT_CONFIG);
        long seed = RandomGenerator.getDefault().nextLong();
        for (int i = 0; i < args.length; i += 2) {
            switch (args[i]) {
                case "--config" -> configPath = Path.of(valueAfter(args, i));
                case "--seed" -> seed = parseSeed(valueAfter(args, i));
                default ->
                    throw new IllegalArgumentException("Неизвестный аргумент: " + args[i]
                            + ". Поддерживаются --config <путь> и --seed <целое число>");
            }
        }

        GameState state = new Game(ConfigLoader.load(configPath)).newGame(new Random(seed));

        System.out.println("Конфиг: " + configPath);
        System.out.println("seed: " + seed + "  (повторный запуск с этим seed даст то же поле)");
        System.out.println("Ходов: " + state.movesLimit());
        System.out.println();
        System.out.println(BoardView.render(state.board()));
    }

    private static String valueAfter(String[] args, int flagIndex) {
        if (flagIndex + 1 == args.length) {
            throw new IllegalArgumentException("После " + args[flagIndex] + " нужно значение");
        }
        return args[flagIndex + 1];
    }

    private static long parseSeed(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("seed должен быть целым числом, получено: " + value, e);
        }
    }
}
