package academy.dealradar.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigReaderTest {

    private static final String CONFIG_TEMPLATE = """
            {
              "timeoutMs": %d,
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

    private static final String VALID_CONFIG = String.format(Locale.ROOT, CONFIG_TEMPLATE, 2000);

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
    @DisplayName("Неизвестный ID провайдера отклоняется при чтении конфигурации")
    void rejectsUnknownProviderId() throws IOException {
        Path path = writeConfig(VALID_CONFIG.replace("\"provider-a\"", "\"partner-a\""));

        var error = assertThrows(IllegalArgumentException.class, () -> ConfigReader.read(path));

        assertTrue(error.getMessage().contains("partner-a"), error::getMessage);
    }

    @Test
    @DisplayName("В сообщении об ошибке указана причина, по которой таймаут недопустим")
    void reportsConfigurationValidationReason() throws IOException {
        Path path = writeConfig(String.format(Locale.ROOT, CONFIG_TEMPLATE, 0));

        var error = assertThrows(IllegalArgumentException.class, () -> ConfigReader.read(path));

        assertTrue(error.getMessage().contains("Таймаут должен быть положительным"), error::getMessage);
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
