package academy.fiveletters.game;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Инварианты конструктора словаря, которые не покрывают обязательные тесты. */
@DisplayName("Инварианты словаря")
class DictionaryInvariantsTest {

    @Test
    @DisplayName("Повторяющиеся слова отклоняются: список и множество не могут разойтись")
    void duplicateWordsAreRejected() {
        assertThatThrownBy(() -> new Dictionary(List.of("озеро", "арбуз", "озеро")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("озеро");
    }
}
