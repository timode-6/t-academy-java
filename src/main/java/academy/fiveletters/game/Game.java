package academy.fiveletters.game;

import java.util.Random;

public final class Game {

    private Game() {}

    public static GameSession startGame(Dictionary dictionary, int maxAttempts, long seed) {
        Random random = new Random(seed);
        String answer = dictionary.pick(random);
        return new GameSession(answer, maxAttempts);
    }
}
