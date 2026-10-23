package academy.fiveletters.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.fiveletters.game.Dictionary;
import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.GuessResult;
import academy.fiveletters.game.RejectionReason;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: валидация ввода. */
@DisplayName("MR2. Валидация ввода")
class GuessValidationTest {

    private static final int MAX_ATTEMPTS = 6;

    private final Dictionary dictionary = new Dictionary(List.of("озеро"));

    private GameSession freshSession() {
        return Game.startGame(dictionary, MAX_ATTEMPTS, 1L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"дом", "домики", ""})
    @DisplayName("Слово не из 5 букв отклоняется: \"{0}\"")
    void wordOfWrongLengthIsRejected(String guess) {
        assertThat(Game.applyGuess(freshSession(), dictionary, guess))
                .isEqualTo(new GuessResult.Rejected(RejectionReason.WRONG_LENGTH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"дом12", "дом!!", "до ма"})
    @DisplayName("Ввод с не-буквами отклоняется: \"{0}\"")
    void nonLetterInputIsRejected(String guess) {
        assertThat(Game.applyGuess(freshSession(), dictionary, guess))
                .isEqualTo(new GuessResult.Rejected(RejectionReason.NOT_LETTERS));
    }

    @Test
    @DisplayName("Слово, которого нет в словаре, отклоняется")
    void wordOutsideDictionaryIsRejected() {
        assertThat(Game.applyGuess(freshSession(), dictionary, "арбуз"))
                .isEqualTo(new GuessResult.Rejected(RejectionReason.NOT_IN_DICTIONARY));
    }

    @Test
    @DisplayName("Некорректный ввод не тратит попытку")
    void invalidInputDoesNotConsumeAttempt() {
        GameSession session = freshSession();

        Game.applyGuess(session, dictionary, "дом");
        Game.applyGuess(session, dictionary, "12345");
        Game.applyGuess(session, dictionary, "арбуз");

        assertThat(session.attemptsUsed()).isZero();
        assertThat(session.attemptsLeft()).isEqualTo(MAX_ATTEMPTS);
        assertThat(session.attemptsHistory()).isEmpty();
    }

    @Test
    @DisplayName("Ввод не зависит от регистра: \"ОЗЕРО\" и \"озеро\" обрабатываются одинаково")
    void inputIsCaseInsensitive() {
        GuessResult upperCase = Game.applyGuess(freshSession(), dictionary, "ОЗЕРО");
        GuessResult lowerCase = Game.applyGuess(freshSession(), dictionary, "озеро");

        assertThat(upperCase).isEqualTo(lowerCase);
        assertThat(upperCase)
                .isInstanceOfSatisfying(
                        GuessResult.Accepted.class,
                        accepted -> assertThat(accepted.guess()).isEqualTo("озеро"));
    }
}
