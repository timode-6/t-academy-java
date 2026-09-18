package academy.fiveletters;

import academy.fiveletters.game.DictionaryLoader;
import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import java.util.random.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в игру «5 букв». */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final int DEFAULT_MAX_ATTEMPTS = 6;

    private static final String SEED_OPTION = "--seed";

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        long seed = readSeed(args);
        GameSession session = Game.startGame(DictionaryLoader.loadDefault(), DEFAULT_MAX_ATTEMPTS, seed);

        System.out.println("«5 букв»");
        System.out.println("seed: " + seed + "  (повторный запуск с этим seed загадает то же слово)");
        System.out.println("Попыток: " + session.maxAttempts());
        System.out.println("Статус: " + session.status());
        System.out.println("Слово загадано. Ввод попыток появится в MR3.");
    }

    private static long readSeed(String[] args) {
        for (int i = 0; i < args.length; i++) {
            if (SEED_OPTION.equals(args[i])) {
                if (i + 1 >= args.length) {
                    throw new IllegalArgumentException("После " + SEED_OPTION + " ожидается число");
                }
                return parseSeed(args[i + 1]);
            }
        }
        return RandomGenerator.getDefault().nextLong();
    }

    private static long parseSeed(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Не удалось разобрать seed: " + value, e);
        }
    }
}
