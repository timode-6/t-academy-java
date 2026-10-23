package academy.fiveletters.cli;

import academy.fiveletters.game.Dictionary;
import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.GameStatus;
import academy.fiveletters.game.GuessResult;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

/* Меню и цикл партии */
public final class ConsoleApp {

    private static final String MENU = """
            1 — новая игра
            2 — выход""";

    private static final String NEW_GAME = "1";
    private static final String EXIT = "2";

    private final Dictionary dictionary;
    private final int maxAttempts;
    private final Random random;
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleApp(Dictionary dictionary, int maxAttempts, long seed, Scanner scanner, PrintStream out) {
        this.dictionary = dictionary;
        this.maxAttempts = maxAttempts;
        this.random = new Random(seed);
        this.scanner = scanner;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.println(MENU);
            Optional<String> lineOpt = readLine();

            if (lineOpt.isEmpty()) {
                return;
            }

            String choice = lineOpt.get().trim();
            switch (choice) {
                case NEW_GAME -> playOneGame();
                case EXIT -> {
                    return;
                }
                default -> out.println("Неизвестный пункт меню. Пожалуйста, выберите 1 или 2.");
            }
        }
    }

    private void playOneGame() {
        GameSession session = Game.startGame(dictionary, maxAttempts, random.nextLong());
        out.println("Загадано слово из " + Dictionary.WORD_LENGTH + " букв. Попыток: " + maxAttempts);

        while (!session.status().isFinished()) {
            Optional<String> lineOpt = readLine();
            if (lineOpt.isEmpty()) {
                return;
            }

            String guess = lineOpt.get().trim();
            GuessResult result = Game.applyGuess(session, dictionary, guess);

            switch (result) {
                case GuessResult.Rejected rejected -> out.println(OutputFormat.rejection(rejected.reason()));
                case GuessResult.Accepted accepted -> {
                    out.println(OutputFormat.attempt(accepted.guess(), accepted.statuses()));
                    if (!accepted.status().isFinished()) {
                        out.println(OutputFormat.attemptsLeft(session.attemptsLeft()));
                    }
                }
            }
        }

        if (session.status() == GameStatus.WIN) {
            out.println(OutputFormat.win(session.attemptsUsed()));
        } else {
            out.println(OutputFormat.loss(session.answer()));
        }
    }

    private Optional<String> readLine() {
        return scanner.hasNextLine() ? Optional.of(scanner.nextLine()) : Optional.empty();
    }
}
