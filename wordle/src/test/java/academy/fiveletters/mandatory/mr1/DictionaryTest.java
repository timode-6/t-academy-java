package academy.fiveletters.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.fiveletters.game.Dictionary;
import academy.fiveletters.game.DictionaryLoader;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: словарь. */
@DisplayName("MR1. Словарь")
class DictionaryTest {

    private static final int MINIMUM_WORDS = 50;
    private static final int WORD_LENGTH = 5;

    @Test
    @DisplayName("Словарь содержит не меньше 50 слов")
    void dictionaryContainsAtLeastFiftyWords() {
        var dictionary = DictionaryLoader.loadDefault();

        assertThat(dictionary.size())
                .as("В словаре должно быть не меньше %d слов", MINIMUM_WORDS)
                .isGreaterThanOrEqualTo(MINIMUM_WORDS);
    }

    @Test
    @DisplayName("Все слова словаря состоят ровно из 5 букв")
    void allWordsAreExactlyFiveLettersLong() {
        var dictionary = DictionaryLoader.loadDefault();

        assertThat(dictionary.words())
                .isNotEmpty()
                .allSatisfy(word -> assertThat(word).hasSize(WORD_LENGTH));
    }

    @Test
    @DisplayName("Пустой словарь приводит к ошибке, а не к запуску игры без слова")
    void emptyDictionaryIsRejected() {
        assertThatThrownBy(() -> new Dictionary(List.of()))
                .as("Словарь без слов нельзя создать: игру было бы не с чем начинать")
                .isInstanceOf(IllegalArgumentException.class);
    }
}
