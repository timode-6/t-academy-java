package academy.fiveletters.game;

public enum GameStatus {
    IN_PROGRESS,
    WIN,
    LOSE;

    public boolean isFinished() {
        return this != IN_PROGRESS;
    }
}
