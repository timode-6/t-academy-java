package academy.fiveletters.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Модель игровой сессии")
class GameSessionTest {

    @Test
    @DisplayName("Новая сессия начинается с пустой историей и статусом IN_PROGRESS")
    void shouldInitializeCorrectly() {
        GameSession session = new GameSession("груша", 6);

        assertThat(session.answer()).isEqualTo("груша");
        assertThat(session.maxAttempts()).isEqualTo(6);
        assertThat(session.attemptsUsed()).isZero();
        assertThat(session.attemptsLeft()).isEqualTo(6);
        assertThat(session.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(session.attemptsHistory()).isEmpty();
    }

    @Test
    @DisplayName("Сессия без загаданного слова не создаётся")
    void shouldThrowNpeWhenAnswerIsNull() {
        assertThatThrownBy(() -> new GameSession(null, 5))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("answer");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    @DisplayName("Неположительный лимит попыток отклоняется")
    void shouldThrowExceptionWhenMaxAttemptsIsInvalid(int invalidMaxAttempts) {
        assertThatThrownBy(() -> new GameSession("сорок", invalidMaxAttempts))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Лимит попыток должен быть положительным");
    }

    @Test
    @DisplayName("Записанная попытка попадает в историю и двигает счётчики и статус")
    void shouldRecordAttemptsAndTrackState() {
        GameSession session = new GameSession("отбор", 3);

        session.record("около", GameStatus.IN_PROGRESS);

        assertThat(session.attemptsUsed()).isEqualTo(1);
        assertThat(session.attemptsLeft()).isEqualTo(2);
        assertThat(session.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(session.attemptsHistory()).containsExactly("около");

        session.record("отбор", GameStatus.WIN);

        assertThat(session.attemptsUsed()).isEqualTo(2);
        assertThat(session.attemptsLeft()).isEqualTo(1);
        assertThat(session.status()).isEqualTo(GameStatus.WIN);
        assertThat(session.attemptsHistory()).containsExactly("около", "отбор");
    }

    @Test
    @DisplayName("Завершённая партия больше не принимает попытки")
    void shouldThrowExceptionWhenRecordingOnFinishedGame() {
        GameSession session = new GameSession("арбуз", 5);
        session.record("арбуз", GameStatus.WIN);

        assertThatThrownBy(() -> session.record("блоки", GameStatus.IN_PROGRESS))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("История попыток не меняется снаружи")
    void shouldReturnImmutableHistoryList() {
        GameSession session = new GameSession("арбуз", 5);
        session.record("камни", GameStatus.IN_PROGRESS);

        List<String> history = session.attemptsHistory();

        assertThatThrownBy(() -> history.add("озеро")).isInstanceOf(UnsupportedOperationException.class);
    }
}
