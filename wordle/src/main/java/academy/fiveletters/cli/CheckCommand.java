package academy.fiveletters.cli;

import academy.fiveletters.game.LetterMatcher;
import java.io.PrintStream;
import java.util.Locale;

public final class CheckCommand {

    public static final String NAME = "check";

    private static final String ANSWER_OPTION = "--answer";
    private static final String GUESS_OPTION = "--guess";

    private CheckCommand() {}

    public static void run(String[] args, PrintStream out) {
        String answer = requiredOption(args, ANSWER_OPTION).toLowerCase(Locale.ROOT);
        String guess = requiredOption(args, GUESS_OPTION).toLowerCase(Locale.ROOT);
        out.println(OutputFormat.attempt(guess, LetterMatcher.evaluate(answer, guess)));
    }

    private static String requiredOption(String[] args, String option) {
        for (int i = 0; i < args.length - 1; i++) {
            if (option.equals(args[i])) {
                return args[i + 1];
            }
        }
        throw new IllegalArgumentException("Не задан обязательный аргумент " + option);
    }
}
