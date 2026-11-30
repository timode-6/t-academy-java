package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.FunctionPresets;
import academy.moodcover.render.Palette;
import academy.moodcover.render.Preset;
import academy.moodcover.render.Variation;
import academy.moodcover.render.WeightedVariation;
import academy.moodcover.support.CliRunner;
import academy.moodcover.support.ConfigTestSupport;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: конфигурация. */
@DisplayName("MR2. Конфигурация")
class ConfigTest {

    @TempDir
    Path tempDir;

    @ParameterizedTest
    @ValueSource(strings = {"--width", "--height", "--iterations", "--threads"})
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option) {
        for (String value : new String[] {"0", "-1"}) {
            var result = CliRunner.run(tempDir, null, option, value);
            assertThat(result.exitCode()).isNotZero();
            assertThat(result.stderr()).contains("Error:", option.substring(2));
        }
        assertThat(tempDir.resolve("result.png")).doesNotExist();
    }

    @Test
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected() throws IOException {
        var cliResult = CliRunner.run(tempDir, null, "--functions=");
        assertThat(cliResult.exitCode()).isNotZero();
        assertThat(cliResult.stderr()).contains("Error:", "functions");

        Path config = writeConfig("{\"functions\": []}");
        var jsonResult = CliRunner.run(tempDir, null, "--config", config.toString());
        assertThat(jsonResult.exitCode()).isNotZero();
        assertThat(jsonResult.stderr()).contains("Error:", "functions");
    }

    @Test
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected() {
        var result = CliRunner.run(tempDir, null, "--functions", "spiral:1.0");
        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("Error: unknown transformation: spiral");
    }

    @Test
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected() {
        var result = CliRunner.run(tempDir, null, "--output", "result.jpg");
        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("Error:", "output", ".png");
        assertThat(tempDir.resolve("result.jpg")).doesNotExist();
    }

    @Test
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson() throws IOException {
        Path file = writeConfig("""
                {
                  "width": 64, "height": 48, "iterations": 2000,
                  "seed": 42, "threads": 2, "output": "from-json.png",
                  "preset": "energy", "palette": "mono",
                  "functions": [{"name": "linear", "weight": 1.5}],
                  "affineParams": [{"a": 0.5, "b": 0, "c": 0.2, "d": 0, "e": 0.5, "f": 0}]
                }
                """);
        var config = ConfigTestSupport.load("--config", file.toString());
        assertThat(config.width()).isEqualTo(64);
        assertThat(config.height()).isEqualTo(48);
        assertThat(config.iterations()).isEqualTo(2000L);
        assertThat(config.seed()).isEqualTo(42L);
        assertThat(config.threads()).isEqualTo(2);
        assertThat(config.output()).isEqualTo(Path.of("from-json.png"));
        assertThat(config.palette()).isEqualTo(Palette.MONO);
        assertThat(config.variations()).containsExactly(new WeightedVariation(Variation.LINEAR, 1.5));
        assertThat(config.affines()).containsExactly(new AffineTransform(0.5, 0, 0.2, 0, 0.5, 0));

        var result = CliRunner.run(tempDir, null, "--config", file.toString());
        assertThat(result.exitCode()).as("%s", result).isZero();
        Path png = tempDir.resolve("from-json.png");
        assertThat(png).exists();
        assertThat(Files.size(png)).isPositive();
        var image = ImageIO.read(png.toFile());
        assertThat(image.getWidth()).isEqualTo(64);
        assertThat(image.getHeight()).isEqualTo(48);
    }

    @Test
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected() throws IOException {
        Path file = writeConfig("{\"width\": }");
        var result = CliRunner.run(tempDir, null, "--config", file.toString());
        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("Error:", "JSON");
        assertThat(tempDir.resolve("result.png")).doesNotExist();
    }

    @Test
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps() throws IOException {
        Path file = writeConfig("{\"seed\": 17}");
        var config = ConfigTestSupport.load("--config", file.toString());
        assertThat(config.width()).isEqualTo(1920);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.iterations()).isEqualTo(2500L);
        assertThat(config.threads()).isEqualTo(1);
        assertThat(config.seed()).isEqualTo(17L);
        assertThat(config.output()).isEqualTo(Path.of("result.png"));
        assertThat(config.palette()).isEqualTo(Palette.WARM);
        assertThat(config.variations()).isEqualTo(FunctionPresets.variations(Preset.CHILL));
        assertThat(config.affines()).isEqualTo(FunctionPresets.affines(Preset.CHILL));
        assertThat(ConfigTestSupport.load().seed()).isEqualTo(5L);
    }

    @Test
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson() throws IOException {
        Path file = writeConfig("{\"threads\": 2, \"width\": 64, \"height\": 48, \"palette\": \"cold\"}");
        var config = ConfigTestSupport.load(
                "--config", file.toString(), "--threads", "4", "--width", "80", "--palette", "neon");
        assertThat(config.threads()).isEqualTo(4);
        assertThat(config.width()).isEqualTo(80);
        assertThat(config.height()).isEqualTo(48);
        assertThat(config.palette()).isEqualTo(Palette.NEON);
    }

    private Path writeConfig(String content) throws IOException {
        return Files.writeString(tempDir.resolve("config.json"), content);
    }
}
