package academy.dealradar.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigReaderTest {

    private static final String VALID_CONFIG = """
            {
              "timeoutMs": 2000,
              "retryCount": 2,
              "currency": "RUB",
              "providers": [
                {
                  "id": "provider-a",
                  "url": "http://localhost:8085/provider-a/offers"
                }
              ],
              "products": [
                {
                  "id": "headphones-x",
                  "targetPriceMinor": 0
                }
              ]
            }
            """;

    @TempDir
    Path tempDir;

    private Path writeConfig(String json) throws IOException {
        Path path = tempDir.resolve("config.json");
        Files.writeString(path, json);
        return path;
    }

    @Test
    @DisplayName("Корректный конфиг успешно читается")
    void readsValidConfig() throws IOException {
        var config = ConfigReader.read(writeConfig(VALID_CONFIG));

        assertEquals("RUB", config.currency());
        assertEquals(0L, config.products().getFirst().targetPriceMinor());
        assertEquals("provider-a", config.providers().getFirst().id());
    }

    @Test
    @DisplayName("Неправильные типы валюты отклоняются")
    void rejectsInvalidCurrencyTypes() throws IOException {
        for (String value : new String[] {"123", "true", "12.5"}) {
            String json = VALID_CONFIG.replace("\"currency\": \"RUB\"", "\"currency\": " + value);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> ConfigReader.read(writeConfig(json)),
                    "Должна быть отклонена валюта: " + value);
        }
    }

    @Test
    @DisplayName("Отсутствующее обязательное поле отклоняется")
    void rejectsMissingRequiredFields() throws IOException {
        String json = """
            {
              "timeoutMs": 2000,
              "retryCount": 2,
              "currency": "RUB",
              "providers": [
                {
                  "id": "provider-a",
                  "url": "http://localhost:8085/provider-a/offers"
                }
              ],
              "products": [
                {
                  "id": "headphones-x"
                }
              ]
            }
            """;

        assertThrows(IllegalArgumentException.class, () -> ConfigReader.read(writeConfig(json)));
    }

    @Test
    @DisplayName("Лишний JSON после конфига отклоняется")
    void rejectsTrailingJson() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> ConfigReader.read(writeConfig(VALID_CONFIG + "{}")));
    }
}
