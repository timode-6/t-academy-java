package academy.cashbackmerge.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Здесь проверяется что читается из JSON и какие ошибки видит человек, который этот JSON правит */
@DisplayName("Загрузка конфига кампании")
class ConfigLoaderTest {

    private static final Path EXAMPLE_CONFIG = Path.of("config", "campaign.example.json");

    private static final String VALID = """
            {
              "_note": "комментарий в корне разрешён",
              "boardSize": 4,
              "movesLimit": 100,
              "spawnRules": [
                { "cashback": "1", "probability": "0.85" },
                { "cashback": "2", "probability": "0.15" }
              ],
              "rewardTable": [
                { "cashback": "2",  "reward": "0" },
                { "cashback": "32", "reward": "2000" }
              ],
              "maxRewardCashback": "32",
              "maxRewardAllowedRate": "0.20"
            }
            """;

    private static String validWith(String original, String replacement) {
        assertThat(VALID).as("фрагмент для замены есть в конфиге").contains(original);
        return VALID.replace(original, replacement);
    }

    @Test
    @DisplayName("Пример конфига из репозитория загружается")
    void exampleConfigLoads() {
        CampaignConfig config = ConfigLoader.load(EXAMPLE_CONFIG);

        assertThat(config.boardSize()).isEqualTo(4);
        assertThat(config.movesLimit()).isEqualTo(100);
        assertThat(config.spawnRules()).hasSize(2);
        assertThat(config.rewardTable()).hasSize(5);
        assertThat(config.maxRewardCashback()).isEqualTo(32);
    }

    @Test
    @DisplayName("Вероятности читаются точно: \"0.85\" остаётся 0.85, а не 0.8499999…")
    void probabilitiesKeepExactPrecision() {
        CampaignConfig config = ConfigLoader.parse(VALID);

        assertThat(config.spawnRules().get(0).probability())
                .as("BigDecimal из строки хранит и значение, и масштаб; double потерял бы точность ещё при чтении")
                .isEqualTo(new BigDecimal("0.85"));
        assertThat(config.maxRewardAllowedRate()).isEqualTo(new BigDecimal("0.20"));
    }

    @Test
    @DisplayName("Нарушенный инвариант приходит сообщением самой проверки, а не исключением Jackson")
    void invariantViolationKeepsItsMessage() {
        assertThatThrownBy(() -> ConfigLoader.parse(validWith("\"0.15\"", "\"0.20\"")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1.05");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(
            delimiter = '|',
            value = {
                "опечатка в ключе - значит, нет нужного поля | \"movesLimit\" | \"moveLimit\" | movesLimit",
                "лишнее неизвестное поле | \"boardSize\": 4, | \"boardSize\": 4, \"maxRewardRate\": \"0.2\", | maxRewardRate",
                "опечатка во вложенном правиле | \"probability\": \"0.15\" | \"probabilty\": \"0.15\" | probability",
                "пропущенное вложенное поле | , \"probability\": \"0.15\" | '' | probability",
                "пропущенное целое поле - не ноль по умолчанию | , \"reward\": \"2000\" | '' | reward",
                "null вместо числа: причина без имени поля, но строка указана | \"boardSize\": 4 | \"boardSize\": null | строка 3",
                "null вместо значения | \"maxRewardAllowedRate\": \"0.20\" | \"maxRewardAllowedRate\": null | maxRewardAllowedRate",
                "null внутри списка | \"spawnRules\": [ | \"spawnRules\": [ null, | spawnRules",
                "дробное число вместо целого | \"movesLimit\": 100 | \"movesLimit\": 100.9 | 100.9"
            })
    @DisplayName("Ошибка в JSON останавливает загрузку и показывает, где она, — а не подставляет ноль")
    void mistakeIsReportedWithItsPlace(String mistake, String original, String replacement, String mentioned) {
        assertThatThrownBy(() -> ConfigLoader.parse(validWith(original, replacement)))
                .as(mistake)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(mentioned)
                .hasMessageContaining("строка");
    }

    @Test
    @DisplayName("Пропущенное поле верхнего уровня называется по имени")
    void missingTopLevelFieldIsNamed() {
        String withoutRate = validWith(",\n  \"maxRewardAllowedRate\": \"0.20\"", "");

        assertThatThrownBy(() -> ConfigLoader.parse(withoutRate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maxRewardAllowedRate");
    }

    @Test
    @DisplayName("Повторяющийся ключ - ошибка")
    void duplicateKeyIsRejected() {
        assertThatThrownBy(
                        () -> ConfigLoader.parse(validWith("\"boardSize\": 4,", "\"boardSize\": 4, \"boardSize\": 5,")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("boardSize");
    }

    @Test
    @DisplayName("Файл, в котором записан только null, отклоняется понятным сообщением")
    void nullDocumentIsRejected() {
        assertThatThrownBy(() -> ConfigLoader.parse("null"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("пуст");
    }

    @Test
    @DisplayName("Синтаксически битый JSON - ошибка конфига с местом в файле")
    void malformedJsonIsRejected() {
        assertThatThrownBy(() -> ConfigLoader.parse("{ \"boardSize\": 4, "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("строка 1");
    }

    @Test
    @DisplayName("Отсутствующий файл: в сообщении путь к нему")
    void missingFileNamesThePath(@TempDir Path directory) {
        Path absent = directory.resolve("absent.json");

        assertThatThrownBy(() -> ConfigLoader.load(absent))
                .isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining(absent.toString());
    }
}
