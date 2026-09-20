package academy.fiveletters.game;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class Game {

    private Game() {}

    public static GameSession startGame(Dictionary dictionary, int maxAttempts, long seed) {
        Random random = new Random(seed);
        String answer = dictionary.pick(random);
        return new GameSession(answer, maxAttempts);
    }

    public static GuessResult applyGuess(GameSession session, Dictionary dictionary, String guess) {
        if (session.status().isFinished()) {
            return new GuessResult.Rejected(RejectionReason.GAME_FINISHED);
        }

        String normalized = guess.toLowerCase(Locale.ROOT);

        if (normalized.length() != Dictionary.WORD_LENGTH) {
            return new GuessResult.Rejected(RejectionReason.WRONG_LENGTH);
        }

        for (int i = 0; i < normalized.length(); i++) {
            if (!Character.isLetter(normalized.charAt(i))) {
                return new GuessResult.Rejected(RejectionReason.NOT_LETTERS);
            }
        }

        if (!dictionary.contains(normalized)) {
            return new GuessResult.Rejected(RejectionReason.NOT_IN_DICTIONARY);
        }

        List<LetterStatus> statuses = LetterMatcher.evaluate(session.answer(), normalized);

        GameStatus newStatus = GameStatus.IN_PROGRESS;

        boolean isWin = true;
        for (LetterStatus status : statuses) {
            if (status != LetterStatus.CORRECT) {
                isWin = false;
                break;
            }
        }

        if (isWin) {
            newStatus = GameStatus.WIN;
        } else if (session.attemptsUsed() + 1 >= session.maxAttempts()) {
            newStatus = GameStatus.LOSE;
        }

        session.record(normalized, newStatus);

        return new GuessResult.Accepted(normalized, statuses, newStatus);
    }
}
