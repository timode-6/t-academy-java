package academy.fiveletters.cli;

import academy.fiveletters.game.Dictionary;
import academy.fiveletters.game.LetterStatus;
import academy.fiveletters.game.RejectionReason;
import java.util.List;

public final class OutputFormat {

    private static final String CORRECT_SYMBOL = "✅";
    private static final String PRESENT_SYMBOL = "🟡";
    private static final String ABSENT_SYMBOL = "❌";

    private static final int FEW_TO = 4;

    private OutputFormat() {}

    public static String symbols(List<LetterStatus> statuses) {
        StringBuilder result = new StringBuilder(statuses.size());
        for (LetterStatus status : statuses) {
            result.append(
                    switch (status) {
                        case CORRECT -> CORRECT_SYMBOL;
                        case PRESENT -> PRESENT_SYMBOL;
                        case ABSENT -> ABSENT_SYMBOL;
                    });
        }
        return result.toString();
    }

    public static String attempt(String guess, List<LetterStatus> statuses) {
        return symbols(statuses) + " " + guess;
    }

    public static String attemptsLeft(int left) {
        return "Осталось попыток: " + left;
    }

    public static String win(int attemptsUsed) {
        return "Победа! Слово угадано за " + attemptsUsed + " " + attemptsWord(attemptsUsed);
    }

    public static String loss(String answer) {
        return "Неудача. Загаданное слово: " + answer;
    }

    public static String rejection(RejectionReason reason) {
        return switch (reason) {
            case GAME_FINISHED -> "Партия уже закончена.";
            case WRONG_LENGTH -> "Нужно ровно " + Dictionary.WORD_LENGTH + " букв.";
            case NOT_LETTERS -> "Только буквы: без цифр, пробелов и знаков препинания.";
            case NOT_IN_DICTIONARY -> "Такого слова нет в словаре.";
        };
    }

    private static String attemptsWord(int count) {
        if (count == 1) {
            return "попытку";
        }
        return count >= 2 && count <= FEW_TO ? "попытки" : "попыток";
    }
}
