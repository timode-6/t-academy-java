package academy.moodcover.config;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.Palette;
import academy.moodcover.render.Preset;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.WeightedVariation;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Объединяет проверенный JSON, параметры CLI и значения пресета по умолчанию. */
public final class ConfigResolver {

    private static final long DEFAULT_SEED = 5L;

    private ConfigResolver() {}

    public static RenderConfig resolve(CliOptions cli) {
        return resolve(cli.common(), cli.threads(), cli.output());
    }

    private static RenderConfig resolve(CommonCliOptions cli, @Nullable Integer threads, @Nullable String output) {

        Path configPath = cli.configPath();
        JsonConfig json = configPath == null ? new JsonConfig() : JsonConfigReader.read(configPath);
        String presetName = cli.preset();
        Preset preset = choose(presetName == null ? null : Preset.parse(presetName), json.preset(), Preset.CHILL);
        String paletteName = cli.palette();
        Palette palette =
                choose(paletteName == null ? null : Palette.parse(paletteName), json.palette(), preset.palette());
        String functions = cli.functions();
        List<WeightedVariation> variations = choose(
                functions == null ? null : CliValueParser.parseFunctions(functions),
                json.functions(),
                preset.variations());
        String affineParams = cli.affineParams();
        List<AffineTransform> affines = choose(
                affineParams == null ? null : CliValueParser.parseAffines(affineParams),
                json.affines(),
                preset.affines());
        return new RenderConfig(
                choose(cli.width(), json.width(), preset.width()),
                choose(cli.height(), json.height(), preset.height()),
                choose(cli.iterations(), json.iterations(), preset.iterations()),
                choose(cli.seed(), json.seed(), DEFAULT_SEED),
                choose(output == null ? null : Path.of(output), json.output(), Path.of("result.png")),
                affines,
                variations,
                palette,
                choose(threads, json.threads(), 1),
                choose(cli.gamma(), json.gamma(), RenderConfig.DEFAULT_GAMMA),
                choose(cli.symmetryLevel(), json.symmetryLevel(), RenderConfig.DEFAULT_SYMMETRY_LEVEL));
    }

    public static RenderConfig resolve(BenchmarkOptions options) {
        return resolve(options.common(), 1, null);
    }

    private static <T> T choose(@Nullable T cli, @Nullable T json, T fallback) {
        return cli != null ? cli : json != null ? json : fallback;
    }
}
