package academy.fiveletters.cli;

import academy.fiveletters.game.Dictionary;
import academy.fiveletters.game.LetterStatus;
import academy.fiveletters.game.RejectionReason;
import java.util.List;

public final class OutputFormat {

    private static final String CORRECT_SYMBOL = "✅";
    private static final String PRESENT_SYMBOL = "🟡";
    private static final String ABSENT_SYMBOL = "❌";

    private static final int HUNDRED = 100;
    private static final int TEN = 10;
    private static final int TEENS_FROM = 11;
    private static final int TEENS_TO = 14;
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
        int lastTwoDigits = count % HUNDRED;
        if (lastTwoDigits >= TEENS_FROM && lastTwoDigits <= TEENS_TO) {
            return "попыток";
        }
        int lastDigit = count % TEN;
        if (lastDigit == 1) {
            return "попытку";
        }
        if (lastDigit >= 2 && lastDigit <= FEW_TO) {
            return "попытки";
        }
        return "попыток";
    }
}
