package academy.fiveletters.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.fiveletters.game.DictionaryLoader;
import academy.fiveletters.support.CliRunner;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: меню и режим автопроверки. Программа запускается отдельным процессом. */
@DisplayName("MR3. Меню и детерминированный режим")
class MenuTest {

    private static final String SEED = "42";
    private static final String GAME_STARTED = "Загадано слово из";

    private static final String VALID_WORD =
            DictionaryLoader.loadDefault().words().getFirst();

    private static String playUntilGameEnds() {
        return (VALID_WORD + "\n").repeat(6);
    }

    private static long occurrences(String text, String fragment) {
        return Pattern.compile(Pattern.quote(fragment)).matcher(text).results().count();
    }

    @Test
    @DisplayName("Некорректный пункт меню не роняет программу")
    void invalidMenuChoiceDoesNotCrash() {
        var result = CliRunner.runWithInput("abc\n\n3\n2\n", "--seed", SEED);

        assertThat(result.exitCode()).as(result.toString()).isZero();
        assertThat(occurrences(result.stdout(), "Неизвестный пункт меню")).isEqualTo(3);
    }

    @Test
    @DisplayName("Можно сыграть несколько партий подряд без перезапуска")
    void severalGamesInARow() {
        String input = "1\n" + playUntilGameEnds() + "1\n" + playUntilGameEnds() + "2\n";

        var result = CliRunner.runWithInput(input, "--seed", SEED);

        assertThat(result.exitCode()).as(result.toString()).isZero();
        assertThat(occurrences(result.stdout(), GAME_STARTED)).isEqualTo(2);
    }

    @Test
    @DisplayName("Детерминированный режим даёт предсказуемый вывод для автопроверки")
    void deterministicModeProducesPredictableOutput() {
        String input = "1\n" + playUntilGameEnds() + "2\n";

        var first = CliRunner.runWithInput(input, "--seed", SEED);
        var second = CliRunner.runWithInput(input, "--seed", SEED);

        assertThat(first.exitCode()).as(first.toString()).isZero();
        assertThat(first.stdout())
                .as("вывод должен зависеть от загаданного слова, иначе сравнивать нечего")
                .containsAnyOf("Победа!", "Неудача.");
        assertThat(second.stdout()).isEqualTo(first.stdout());
    }
}
