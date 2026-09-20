package academy.fiveletters.game;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class LetterMatcher {

    private LetterMatcher() {}

    public static List<LetterStatus> evaluate(String answer, String guess) {
        Objects.requireNonNull(answer, "answer");
        Objects.requireNonNull(guess, "guess");

        if (answer.length() != Dictionary.WORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Длина ответа должна быть равна " + Dictionary.WORD_LENGTH + ", получено: " + answer.length());
        }
        if (guess.length() != Dictionary.WORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Длина попытки должна быть равна " + Dictionary.WORD_LENGTH + ", получено: " + guess.length());
        }

        LetterStatus[] statuses = new LetterStatus[Dictionary.WORD_LENGTH];

        Map<Character, Integer> freeLettersPool = new HashMap<>();

        for (int i = 0; i < Dictionary.WORD_LENGTH; i++) {
            char answerChar = answer.charAt(i);
            char guessChar = guess.charAt(i);

            if (answerChar == guessChar) {
                statuses[i] = LetterStatus.CORRECT;
            } else {
                freeLettersPool.put(answerChar, freeLettersPool.getOrDefault(answerChar, 0) + 1);
            }
        }

        for (int i = 0; i < Dictionary.WORD_LENGTH; i++) {
            if (statuses[i] == LetterStatus.CORRECT) {
                continue;
            }

            char guessChar = guess.charAt(i);
            int availableCount = freeLettersPool.getOrDefault(guessChar, 0);

            if (availableCount > 0) {
                statuses[i] = LetterStatus.PRESENT;
                freeLettersPool.put(guessChar, availableCount - 1);
            } else {
                statuses[i] = LetterStatus.ABSENT;
            }
        }

        return List.of(statuses);
    }
}
