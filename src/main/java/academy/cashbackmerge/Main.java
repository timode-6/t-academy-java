package academy.cashbackmerge;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.ConfigLoader;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import java.nio.file.Path;
import java.util.Optional;
import java.util.random.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в Cashback Merge. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final String CONFIG_OPTION = "--config";
    private static final String SEED_OPTION = "--seed";
    private static final String DEFAULT_CONFIG = "config/campaign.example.json";

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        Path configPath = Path.of(option(args, CONFIG_OPTION).orElse(DEFAULT_CONFIG));
        long seed = seed(args);

        CampaignConfig config = ConfigLoader.load(configPath);
        GameState state = new Game(config).newGame(seed);

        System.out.println("Конфиг: " + configPath);
        System.out.println("seed: " + seed);
        System.out.println("Ходов: " + state.movesLimit());
        System.out.println();
        System.out.println(state.board().toText());
    }

    /** seed из аргументов или новый, если не задан: тогда он печатается, чтобы партию можно было повторить. */
    private static long seed(String[] args) {
        Optional<String> value = option(args, SEED_OPTION);
        if (value.isEmpty()) {
            return RandomGenerator.getDefault().nextLong();
        }
        try {
            return Long.parseLong(value.get());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Не удалось разобрать seed: " + value.get(), e);
        }
    }

    private static Optional<String> option(String[] args, String name) {
        for (int i = 0; i < args.length - 1; i++) {
            if (name.equals(args[i])) {
                return Optional.of(args[i + 1]);
            }
        }
        return Optional.empty();
    }
}
