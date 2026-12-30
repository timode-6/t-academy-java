package academy.dealradar.config;

import academy.dealradar.json.JsonMapperFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;

public final class ConfigReader {

    private static final ObjectMapper MAPPER = JsonMapperFactory.forConfig();

    private ConfigReader() {}

    public static AppConfig read(Path path) {
        try {
            AppConfig config = MAPPER.readValue(path.toFile(), AppConfig.class);

            if (config == null) {
                throw new IllegalArgumentException("Конфигурация не должна быть пустой");
            }

            return config;
        } catch (IOException exception) {
            String message = exception.getCause() instanceof IllegalArgumentException validation
                    ? path + ": " + validation.getMessage()
                    : exception.getMessage();

            throw new IllegalArgumentException(message, exception);
        }
    }
}
