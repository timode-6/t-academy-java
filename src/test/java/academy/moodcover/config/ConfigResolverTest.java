package academy.moodcover.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.Palette;
import academy.moodcover.render.Preset;
import academy.moodcover.render.Variation;
import academy.moodcover.render.WeightedVariation;
import academy.moodcover.support.CliRunner;
import academy.moodcover.support.ConfigTestSupport;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigResolverTest {
    @TempDir
    Path tempDir;

    @ParameterizedTest
    @EnumSource(Preset.class)
    void moodPresetSuppliesDefaults(Preset preset) {
        var config = ConfigTestSupport.load("--preset", preset.name().toLowerCase(Locale.ROOT));
        assertThat(config.variations()).isEqualTo(preset.variations());
        assertThat(config.affines()).isEqualTo(preset.affines());
        switch (preset) {
            case CHILL -> {
                assertThat(config.palette()).isEqualTo(Palette.WARM);
                assertThat(config.iterations()).isEqualTo(2500L);
                assertThat(config.width()).isEqualTo(1920);
                assertThat(config.height()).isEqualTo(1080);
            }
            case ENERGY -> {
                assertThat(config.palette()).isEqualTo(Palette.NEON);
                assertThat(config.iterations()).isEqualTo(8000L);
                assertThat(config.width()).isEqualTo(1920);
                assertThat(config.height()).isEqualTo(1080);
            }
            case FOCUS -> {
                assertThat(config.palette()).isEqualTo(Palette.COLD);
                assertThat(config.iterations()).isEqualTo(5000L);
                assertThat(config.width()).isEqualTo(1280);
                assertThat(config.height()).isEqualTo(720);
            }
            case PARTY -> {
                assertThat(config.palette()).isEqualTo(Palette.PASTEL);
                assertThat(config.iterations()).isEqualTo(10000L);
                assertThat(config.width()).isEqualTo(1080);
                assertThat(config.height()).isEqualTo(1080);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Palette.class)
    void acceptsAllPalettes(Palette palette) {
        assertThat(ConfigTestSupport.load("--palette", palette.name()).palette())
                .isEqualTo(palette);
    }

    @Test
    void explicitCliListsReplaceJsonListsAndPresetDefaults() throws IOException {
        Path file = writeConfig("""
                {"preset":"chill", "width":120, "functions":[{"name":"linear","weight":1}],
                "affineParams":[{"a":1,"b":0,"c":0,"d":0,"e":1,"f":0}]}
                """);
        var config = ConfigTestSupport.load(
                "--config",
                file.toString(),
                "--preset",
                "party",
                "--functions",
                "swirl:1.0,horseshoe:0.8",
                "--affine-params",
                "0.5,0,0,0,0.5,0;-0.4,0.3,0.2,0.3,0.4,-0.1",
                "--iterations",
                "3000",
                "--seed",
                "-42",
                "--output",
                "custom.png");
        assertThat(config.width()).isEqualTo(120);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.palette()).isEqualTo(Palette.PASTEL);
        assertThat(config.iterations()).isEqualTo(3000L);
        assertThat(config.seed()).isEqualTo(-42L);
        assertThat(config.output()).isEqualTo(Path.of("custom.png"));
        assertThat(config.variations())
                .containsExactly(
                        new WeightedVariation(Variation.SWIRL, 1.0), new WeightedVariation(Variation.HORSESHOE, 0.8));
        assertThat(config.affines())
                .containsExactly(
                        new AffineTransform(0.5, 0, 0, 0, 0.5, 0), new AffineTransform(-0.4, 0.3, 0.2, 0.3, 0.4, -0.1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"swirl:0", "swirl:-1", "swirl:NaN", "swirl:Infinity", "swirl", "linear:1,"})
    void rejectsMalformedFunctions(String value) {
        assertThatThrownBy(() -> ConfigTestSupport.load("--functions", value))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1,2,3", "1,2,3,4,5,NaN", "1,2,3,4,5,6;"})
    void rejectsMalformedAffines(String value) {
        assertThatThrownBy(() -> ConfigTestSupport.load("--affine-params=" + value))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "[]",
                "null",
                "{} {}",
                "{\"width\":1,\"width\":2}",
                "{\"width\":\"20\"}",
                "{\"threads\":1.5}",
                "{\"width\":null}",
                "{\"unknown\":1}",
                "{\"affineParams\":[{\"a\":1}]}",
                "{\"functions\":[{\"name\":\"linear\"}]}",
                "{\"affineParams\":[]}",
                "{\"functions\":null}",
                "{\"threads\":100000}"
            })
    void rejectsInvalidJsonValues(String value) throws IOException {
        Path file = writeConfig(value);
        assertThatThrownBy(() -> ConfigTestSupport.load("--config", file.toString()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"width\":\"abc\"}", "{\"width\":-1}", "{\"width\":null}"})
    void rejectsInvalidJsonEvenWhenCliOverridesWidth(String value) throws IOException {
        Path file = writeConfig(value);
        assertThatThrownBy(() -> ConfigTestSupport.load("--config", file.toString(), "--width", "800"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsInvalidJsonListsEvenWhenCliOverridesThem() throws IOException {
        Path file = writeConfig("{\"functions\":[{\"name\":\"spiral\",\"weight\":1}]}");
        assertThatThrownBy(() -> ConfigTestSupport.load("--config", file.toString(), "--functions", "linear:1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void helpDoesNotRender() {
        var result = CliRunner.run(tempDir, null, "--help");
        assertThat(result.exitCode()).isZero();
        assertThat(result.stdout()).contains("--config", "--functions", "--preset");
        assertThat(tempDir.resolve("result.png")).doesNotExist();
    }

    @Test
    void rejectsUnknownPresetAndPalette() {
        assertThatThrownBy(() -> ConfigTestSupport.load("--preset", "unknown"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Неизвестный пресет");
        assertThatThrownBy(() -> ConfigTestSupport.load("--palette", "unknown"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Неизвестная палитра");
    }

    private Path writeConfig(String content) throws IOException {
        return Files.writeString(tempDir.resolve("config.json"), content);
    }
}
