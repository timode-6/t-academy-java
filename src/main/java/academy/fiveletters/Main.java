package academy.fiveletters;

import academy.fiveletters.cli.CheckCommand;
import academy.fiveletters.cli.ConsoleApp;
import academy.fiveletters.game.Dictionary;
import academy.fiveletters.game.DictionaryLoader;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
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

        if (args.length > 0 && CheckCommand.NAME.equals(args[0])) {
            CheckCommand.run(args, System.out);
            return;
        }

        long seed = readSeed(args);
        Dictionary dictionary = DictionaryLoader.loadDefault();
        System.out.println("«5 букв». seed: " + seed);

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new ConsoleApp(dictionary, DEFAULT_MAX_ATTEMPTS, seed, scanner, System.out).run();
        }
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
