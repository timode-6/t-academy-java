package academy.fiveletters.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;

import academy.fiveletters.game.DictionaryLoader;
import academy.fiveletters.game.Game;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MR1. Воспроизводимость по seed")
class SeedTest {

    private static final int MAX_ATTEMPTS = 6;
    private static final long FIXED_SEED = 42L;
    private static final int SEEDS_TO_TRY = 20;

    @Test
    @DisplayName("Одинаковый seed даёт одинаковое загаданное слово")
    void sameSeedProducesSameAnswer() {
        var dictionary = DictionaryLoader.loadDefault();

        var first = Game.startGame(dictionary, MAX_ATTEMPTS, FIXED_SEED).answer();
        var second = Game.startGame(dictionary, MAX_ATTEMPTS, FIXED_SEED).answer();

        assertThat(second)
                .as("Один и тот же seed обязан давать одно и то же слово")
                .isEqualTo(first);
    }

    @Test
    @DisplayName("Разные seed'ы дают разные слова хотя бы иногда")
    void differentSeedsProduceDifferentAnswers() {
        var dictionary = DictionaryLoader.loadDefault();

        Set<String> answers = new HashSet<>();
        for (long seed = 0; seed < SEEDS_TO_TRY; seed++) {
            answers.add(Game.startGame(dictionary, MAX_ATTEMPTS, seed).answer());
        }

        assertThat(answers)
                .as("%d разных seed'ов дали одно и то же слово — выбор не зависит от seed", SEEDS_TO_TRY)
                .hasSizeGreaterThan(1);
    }
}
