package academy.fiveletters.game;

import java.util.List;

public sealed interface GuessResult {

    record Accepted(String guess, List<LetterStatus> statuses, GameStatus status) implements GuessResult {
        public Accepted {
            statuses = List.copyOf(statuses);
        }
    }

    record Rejected(RejectionReason reason) implements GuessResult {}
}
