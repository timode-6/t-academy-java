package academy.fiveletters.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.fiveletters.game.Dictionary;
import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.GameStatus;
import academy.fiveletters.game.GuessResult;
import academy.fiveletters.game.RejectionReason;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: завершение партии. */
@DisplayName("MR2. Победа и поражение")
class GameOutcomeTest {

    private static final String ANSWER = "озеро";
    private static final String WRONG_BUT_VALID = "арбуз";
    private static final int MAX_ATTEMPTS = 6;

    /** Словарь из одного слова: загаданное слово известно заранее. */
    private final Dictionary answerOnly = new Dictionary(List.of(ANSWER));

    /** Словарь для проверки попыток: в нём есть и ответ, и заведомо неверное слово. */
    private final Dictionary guessable = new Dictionary(List.of(ANSWER, WRONG_BUT_VALID));

    private GameSession sessionWith(int maxAttempts) {
        return Game.startGame(answerOnly, maxAttempts, 1L);
    }

    @Test
    @DisplayName("Угаданное слово переводит сессию в статус WIN")
    void correctGuessWinsTheGame() {
        GameSession session = sessionWith(MAX_ATTEMPTS);

        GuessResult result = Game.applyGuess(session, guessable, ANSWER);

        assertThat(session.status()).isEqualTo(GameStatus.WIN);
        assertThat(result)
                .isInstanceOfSatisfying(
                        GuessResult.Accepted.class,
                        accepted -> assertThat(accepted.status()).isEqualTo(GameStatus.WIN));
    }

    @Test
    @DisplayName("После 6 неудачных попыток сессия переходит в статус LOSE")
    void sixFailedAttemptsLoseTheGame() {
        GameSession session = sessionWith(MAX_ATTEMPTS);

        for (int attempt = 1; attempt < MAX_ATTEMPTS; attempt++) {
            Game.applyGuess(session, guessable, WRONG_BUT_VALID);
            assertThat(session.status()).isEqualTo(GameStatus.IN_PROGRESS);
        }
        Game.applyGuess(session, guessable, WRONG_BUT_VALID);

        assertThat(session.status()).isEqualTo(GameStatus.LOSE);
        assertThat(session.attemptsUsed()).isEqualTo(MAX_ATTEMPTS);
        assertThat(session.attemptsLeft()).isZero();
    }

    @Test
    @DisplayName("При поражении показывается загаданное слово")
    void answerIsRevealedOnLoss() {
        GameSession session = sessionWith(1);

        Game.applyGuess(session, guessable, WRONG_BUT_VALID);

        assertThat(session.status()).isEqualTo(GameStatus.LOSE);
        assertThat(session.answer()).isEqualTo(ANSWER);
    }

    @Test
    @DisplayName("Завершённая партия больше не принимает попытки")
    void finishedGameRejectsFurtherGuesses() {
        GameSession session = sessionWith(MAX_ATTEMPTS);
        Game.applyGuess(session, guessable, ANSWER);

        GuessResult afterWin = Game.applyGuess(session, guessable, WRONG_BUT_VALID);

        assertThat(afterWin).isEqualTo(new GuessResult.Rejected(RejectionReason.GAME_FINISHED));
        assertThat(session.attemptsUsed()).isEqualTo(1);
    }
}
