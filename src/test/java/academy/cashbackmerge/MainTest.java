package academy.cashbackmerge;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Пункт чек-листа MR1: ошибка в конфиге видна человеку понятным сообщением, а не стектрейсом */
@DisplayName("Командная строка")
class MainTest {

    @Test
    @DisplayName("Ошибка в конфиге: одна строка в stderr, без стектрейса, код возврата 2")
    void configErrorIsOneLine(@TempDir Path directory) throws IOException {
        Path config = directory.resolve("broken.json");
        String example = Files.readString(Path.of("config", "campaign.example.json"));
        Files.writeString(config, example.replace("\"movesLimit\": 100", "\"movesLimit\": 0"));

        CliRunner.Result result = CliRunner.run("--config", config.toString());

        assertThat(result.exitCode()).as("%s", result).isEqualTo(Main.EXIT_FAILURE);
        assertThat(result.stderr()).as("%s", result).contains("movesLimit").doesNotContain("Exception");
        assertThat(result.stdout()).as("при ошибке поле не печатается").isEmpty();
    }
}
