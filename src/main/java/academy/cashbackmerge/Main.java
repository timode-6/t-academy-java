package academy.cashbackmerge;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.ConfigLoader;
import academy.cashbackmerge.game.Direction;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import academy.cashbackmerge.game.Replay;
import academy.cashbackmerge.simulation.HtmlReportView;
import academy.cashbackmerge.simulation.ReportView;
import academy.cashbackmerge.simulation.Simulation;
import academy.cashbackmerge.simulation.SimulationReport;
import academy.cashbackmerge.simulation.Strategy;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в Cashback Merge: стартовое поле партии или симуляция кампании (simulate) */
public final class Main {

    static final int EXIT_FAILURE = 2;

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final String DEFAULT_CONFIG = "config/campaign.example.json";
    private static final String DEFAULT_STRATEGY = "random";
    private static final String DEFAULT_PLAYERS = "10000";
    private static final String SIMULATE = "simulate";
    private static final String REPLAY = "replay";

    private static final List<String> BOARD_FLAGS = List.of("--config", "--seed");
    private static final List<String> SIMULATE_FLAGS =
            List.of("--config", "--players", "--strategy", "--seed", "--output");
    private static final List<String> REPLAY_FLAGS = List.of("--config", "--seed", "--moves");

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));
        try {
            String command = args.length > 0 ? args[0] : "";
            switch (command) {
                case SIMULATE -> simulate(options(args, 1, SIMULATE_FLAGS));
                case REPLAY -> replay(options(args, 1, REPLAY_FLAGS));
                default -> showStartBoard(options(args, 0, BOARD_FLAGS));
            }
        } catch (IllegalArgumentException | UncheckedIOException e) {
            // одна понятная строка вместо стектрейса.
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(EXIT_FAILURE);
        }
    }

    private static void showStartBoard(Map<String, String> options) {
        Path configPath = Path.of(options.getOrDefault("--config", DEFAULT_CONFIG));
        long seed = seed(options);
        GameState state = new Game(ConfigLoader.load(configPath)).newGame(new Random(seed));

        System.out.println("Конфиг: " + configPath);
        System.out.println("seed: " + seed + "  (повторный запуск с этим seed даст то же поле)");
        System.out.println("Ходов: " + state.movesLimit());
        System.out.println();
        System.out.println(BoardView.render(state.board()));
    }

    /** Прогоняет партии и пишет отчёт в --output, а если его нет, то в консоль */
    private static void simulate(Map<String, String> options) {
        CampaignConfig config = ConfigLoader.load(Path.of(options.getOrDefault("--config", DEFAULT_CONFIG)));
        Strategy strategy = strategy(options.getOrDefault("--strategy", DEFAULT_STRATEGY));
        int players = players(options.getOrDefault("--players", DEFAULT_PLAYERS));
        long seed = seed(options);

        SimulationReport report =
                new SimulationReport(config, strategy, seed, Simulation.run(config, strategy, players, seed));
        String output = options.get("--output");
        if (output == null) {
            System.out.print(ReportView.render(report));
        } else {
            write(Path.of(output), render(report, output));
            System.out.println("Отчёт записан в " + output + ", статус " + report.status());
        }
    }

    /** Формат отчёта по расширению файла */
    private static String render(SimulationReport report, String output) {
        boolean html = output.toLowerCase(Locale.ROOT).endsWith(".html");
        return html ? HtmlReportView.render(report) : ReportView.render(report);
    }

    /** Повторяет партию по seed и списку ходов: поле после каждого хода и итог */
    private static void replay(Map<String, String> options) {
        String moves = options.get("--moves");
        if (moves == null || !options.containsKey("--seed")) {
            throw new IllegalArgumentException(
                    "Для replay нужны --seed и --moves, например: replay --seed 42 --moves left,up");
        }
        Path configPath = Path.of(options.getOrDefault("--config", DEFAULT_CONFIG));
        CampaignConfig config = ConfigLoader.load(configPath);
        long seed = seed(options);
        Replay replay = Replay.of(new Game(config), seed, directions(moves));

        System.out.println("Конфиг: " + configPath);
        System.out.println("seed: " + seed);
        System.out.print(ReplayView.render(replay, config));
    }

    private static List<Direction> directions(String moves) {
        List<Direction> directions = new ArrayList<>();
        for (String name : moves.split(",")) {
            directions.add(direction(name.strip()));
        }
        return directions;
    }

    private static Direction direction(String name) {
        for (Direction direction : Direction.values()) {
            if (direction.name().equalsIgnoreCase(name)) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Неизвестный ход: " + name + ". Есть up, down, left, right");
    }

    /** Пары «флаг значение», начиная с from. Неизвестный флаг — ошибка */
    private static Map<String, String> options(String[] args, int from, List<String> knownFlags) {
        Map<String, String> options = new HashMap<>();
        for (int i = from; i < args.length; i += 2) {
            if (!knownFlags.contains(args[i])) {
                throw new IllegalArgumentException(
                        "Неизвестный аргумент: " + args[i] + ". Поддерживаются " + String.join(", ", knownFlags));
            }
            options.put(args[i], valueAfter(args, i));
        }
        return options;
    }

    private static String valueAfter(String[] args, int flagIndex) {
        if (flagIndex + 1 == args.length) {
            throw new IllegalArgumentException("После " + args[flagIndex] + " нужно значение");
        }
        return args[flagIndex + 1];
    }

    /** seed из --seed, а если его нет, то случайный: он всё равно печатается, и запуск можно повторить */
    private static long seed(Map<String, String> options) {
        String value = options.get("--seed");
        if (value == null) {
            return RandomGenerator.getDefault().nextLong();
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("seed должен быть целым числом, получено: " + value, e);
        }
    }

    private static int players(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Число игроков должно быть целым, получено: " + value, e);
        }
    }

    /** Стратегия по имени без учёта регистра: random и RANDOM — одно и то же */
    private static Strategy strategy(String name) {
        for (Strategy strategy : Strategy.values()) {
            if (strategy.name().equalsIgnoreCase(name)) {
                return strategy;
            }
        }
        throw new IllegalArgumentException("Неизвестная стратегия: " + name + ". Есть только random");
    }

    private static void write(Path path, String text) {
        try {
            Files.writeString(path, text);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать отчёт в " + path, e);
        }
    }
}
