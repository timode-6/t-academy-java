package academy.fiveletters.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GameSession {

    private final String answer;
    private final int maxAttempts;
    private final List<String> attemptsHistory = new ArrayList<>();

    private GameStatus status = GameStatus.IN_PROGRESS;

    /** Создаётся только через {@link Game#startGame}: снаружи пакета собрать сессию в обход правил нельзя. */
    GameSession(String answer, int maxAttempts) {
        this.answer = Objects.requireNonNull(answer, "answer");
        if (maxAttempts <= 0) {
            throw new IllegalArgumentException("Лимит попыток должен быть положительным, получено " + maxAttempts);
        }
        this.maxAttempts = maxAttempts;
    }

    public String answer() {
        return answer;
    }

    public int maxAttempts() {
        return maxAttempts;
    }

    public int attemptsUsed() {
        return attemptsHistory.size();
    }

    public int attemptsLeft() {
        return maxAttempts - attemptsUsed();
    }

    public List<String> attemptsHistory() {
        return List.copyOf(attemptsHistory);
    }

    public GameStatus status() {
        return status;
    }

    void record(String guess, GameStatus newStatus) {
        if (status.isFinished()) {
            throw new IllegalStateException();
        }

        attemptsHistory.add(guess);
        status = newStatus;
    }
}
