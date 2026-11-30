package academy.moodcover.config;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.FunctionPresets;
import academy.moodcover.render.Palette;
import academy.moodcover.render.Preset;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.WeightedVariation;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "mood-cover",
        mixinStandardHelpOptions = true,
        description = "Генерация изображения фрактального пламени в формате PNG.")
public final class ConfigLoader {

    private static final long DEFAULT_SEED = 5L;
    private static final int AFFINE_COEFFICIENTS = 6;

    @Option(names = "--width", description = "Ширина изображения в пикселях")
    private @Nullable Integer width;

    @Option(names = "--height", description = "Высота изображения в пикселях")
    private @Nullable Integer height;

    @Option(names = "--iterations", description = "Количество итераций алгоритма Chaos Game")
    private @Nullable Long iterations;

    @Option(
            names = "--threads",
            description = "Запрошенное число потоков (поддерживается только однопоточный рендеринг)")
    private @Nullable Integer threads;

    @Option(names = "--seed", description = "Начальное значение генератора случайных чисел")
    private @Nullable Long seed;

    @Option(names = "--output", description = "Путь к выходному PNG-файлу")
    private @Nullable String output;

    @Option(names = "--preset", description = "Пресет настроения: chill, energy, focus, party")
    private @Nullable String preset;

    @Option(names = "--palette", description = "Цветовая палитра: warm, cold, neon, pastel, mono")
    private @Nullable String palette;

    @Option(names = "--functions", description = "Пары имя:вес, разделённые запятыми")
    private @Nullable String functions;

    @Option(names = "--affine-params", description = "Группы коэффициентов a,b,c,d,e,f, разделённые точкой с запятой")
    private @Nullable String affineParams;

    @Option(names = "--config", description = "Путь к файлу конфигурации JSON")
    private @Nullable Path configPath;

    public RenderConfig resolve() {
        JsonConfig json = configPath == null ? JsonConfig.empty() : JsonConfig.read(configPath);
        Preset selectedPreset = Preset.parse(preset == null ? json.text("preset", "chill") : preset);
        PresetDefaults defaults = PresetDefaults.forPreset(selectedPreset);
        int resolvedWidth = width == null ? json.integer("width", defaults.width()) : width;
        int resolvedHeight = height == null ? json.integer("height", defaults.height()) : height;
        long resolvedIterations =
                iterations == null ? json.longNumber("iterations", defaults.iterations()) : iterations;
        int resolvedThreads = threads == null ? json.integer("threads", 1) : threads;
        long resolvedSeed = seed == null ? json.longNumber("seed", DEFAULT_SEED) : seed;
        String resolvedOutput = output == null ? json.text("output", "result.png") : output;
        Palette resolvedPalette = palette == null
                ? Palette.parse(json.text("palette", defaults.palette().name()))
                : Palette.parse(palette);
        List<WeightedVariation> resolvedFunctions = functions == null
                ? json.functions(FunctionPresets.variations(selectedPreset))
                : parseFunctions(functions);
        List<AffineTransform> resolvedAffines = affineParams == null
                ? json.affines(FunctionPresets.affines(selectedPreset))
                : parseAffines(affineParams);
        return new RenderConfig(
                resolvedWidth,
                resolvedHeight,
                resolvedIterations,
                resolvedSeed,
                Path.of(resolvedOutput),
                resolvedAffines,
                resolvedFunctions,
                resolvedPalette,
                resolvedThreads);
    }

    private static List<WeightedVariation> parseFunctions(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Список вариаций (functions) не должен быть пустым");
        }
        List<WeightedVariation> result = new ArrayList<>();
        for (String item : value.split(",", -1)) {
            String[] pair = item.split(":", -1);
            if (pair.length != 2 || pair[0].isBlank()) {
                throw new IllegalArgumentException("Параметр functions должен содержать пары имя:вес: " + item);
            }
            result.add(WeightedVariation.parse(pair[0], parseNumber(pair[1], "functions.weight")));
        }
        return List.copyOf(result);
    }

    private static List<AffineTransform> parseAffines(String value) {
        List<AffineTransform> result = new ArrayList<>();
        for (String group : value.split(";", -1)) {
            String[] parts = group.split(",", -1);
            if (parts.length != AFFINE_COEFFICIENTS) {
                throw new IllegalArgumentException(
                        "Параметр affine-params требует шесть коэффициентов a,b,c,d,e,f в каждой группе");
            }
            double[] coefficients = new double[AFFINE_COEFFICIENTS];
            for (int i = 0; i < coefficients.length; i++) {
                coefficients[i] = parseNumber(parts[i], "affine-params");
            }
            result.add(toAffine(coefficients));
        }
        return List.copyOf(result);
    }

    @SuppressWarnings("checkstyle:MagicNumber")
    private static AffineTransform toAffine(double[] c) {
        return new AffineTransform(c[0], c[1], c[2], c[3], c[4], c[5]);
    }

    private static double parseNumber(String value, String label) {
        try {
            double number = Double.parseDouble(value.trim());
            if (!Double.isFinite(number)) {
                throw new IllegalArgumentException(label + " должен содержать конечное число: " + value);
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " должен содержать число: " + value, exception);
        }
    }
}
