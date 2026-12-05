package academy.moodcover.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class BenchmarkOptionsTest {

    @Test
    @DisplayName("Использует 1, 2, 4 и 8 потоков по умолчанию")
    void usesDefaultThreadCounts() {
        BenchmarkOptions options = new BenchmarkOptions();

        new CommandLine(options).parseArgs();

        assertEquals(List.of(1, 2, 4, 8), options.threadCounts());
    }

    @Test
    @DisplayName("Сохраняет заданный порядок количества потоков")
    void preservesThreadCountOrder() {
        assertEquals(List.of(4, 2, 1), CliValueParser.parseThreadCounts("4, 2, 1"));
    }

    @Test
    @DisplayName("Принимает список из одного потока")
    void acceptsSingleThreadCount() {
        assertEquals(List.of(1), CliValueParser.parseThreadCounts("1"));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                " ",
                "2,4,8",
                "1,1",
                "1,0",
                "1,-2",
                "1,2.5",
                "1,abc",
                "1,2,",
                ",1",
                "1,,2",
                "1,2147483648",
                "1,65",
                "1,100000",
                "100000,1",
                "1,2,4,8,100000"
            })
    @DisplayName("Отклоняет некорректный список потоков")
    void rejectsInvalidThreadCounts(String value) {
        assertThrows(IllegalArgumentException.class, () -> CliValueParser.parseThreadCounts(value));
    }
}
