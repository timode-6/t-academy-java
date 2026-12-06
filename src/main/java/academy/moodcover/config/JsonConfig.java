package academy.moodcover.config;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.Palette;
import academy.moodcover.render.Preset;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Variation;
import academy.moodcover.render.WeightedVariation;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Типизированные параметры JSON; null означает отсутствие поля, а не явный null в файле. */
final class JsonConfig {

    @JsonSetter(nulls = Nulls.FAIL)
    private @Nullable Integer width;

    @JsonSetter(nulls = Nulls.FAIL)
    private @Nullable Integer height;

    @JsonSetter(nulls = Nulls.FAIL)
    private @Nullable Long iterations;

    @JsonSetter(nulls = Nulls.FAIL)
    private @Nullable Long seed;

    @JsonSetter(nulls = Nulls.FAIL)
    private @Nullable Integer threads;

    @JsonSetter(nulls = Nulls.FAIL)
    private @Nullable Double gamma;

    @JsonSetter(nulls = Nulls.FAIL)
    private @Nullable Integer symmetryLevel;

    private @Nullable Path output;
    private @Nullable Preset preset;
    private @Nullable Palette palette;
    private @Nullable List<WeightedVariation> functions;
    private @Nullable List<AffineTransform> affines;

    @JsonSetter(value = "output", nulls = Nulls.FAIL)
    void setOutput(String value) {
        output = Path.of(value);
    }

    @JsonSetter(value = "preset", nulls = Nulls.FAIL)
    void setPreset(String value) {
        preset = Preset.parse(value);
    }

    @JsonSetter(value = "palette", nulls = Nulls.FAIL)
    void setPalette(String value) {
        palette = Palette.parse(value);
    }

    @JsonSetter(value = "functions", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    void setFunctions(List<FunctionEntry> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Список вариаций (functions) не должен быть пустым");
        }
        functions = values.stream().map(FunctionEntry::toVariation).toList();
    }

    @JsonSetter(value = "affineParams", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    void setAffines(List<AffineTransform> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Список преобразований (affineParams) не должен быть пустым");
        }
        for (AffineTransform affine : values) {
            if (!Double.isFinite(affine.a())
                    || !Double.isFinite(affine.b())
                    || !Double.isFinite(affine.c())
                    || !Double.isFinite(affine.d())
                    || !Double.isFinite(affine.e())
                    || !Double.isFinite(affine.f())) {
                throw new IllegalArgumentException("Коэффициенты affineParams должны быть конечными числами");
            }
        }
        affines = List.copyOf(values);
    }

    /** Проверяет все заданные скалярные поля до применения CLI. */
    void validate() {
        RenderConfig.validateParameters(width, height, iterations, threads, output);
        RenderConfig.validateEffects(gamma, symmetryLevel);
    }

    @Nullable
    Integer width() {
        return width;
    }

    @Nullable
    Integer height() {
        return height;
    }

    @Nullable
    Long iterations() {
        return iterations;
    }

    @Nullable
    Long seed() {
        return seed;
    }

    @Nullable
    Integer threads() {
        return threads;
    }

    @Nullable
    Path output() {
        return output;
    }

    @Nullable
    Preset preset() {
        return preset;
    }

    @Nullable
    Palette palette() {
        return palette;
    }

    @Nullable
    List<WeightedVariation> functions() {
        return functions;
    }

    @Nullable
    List<AffineTransform> affines() {
        return affines;
    }

    @Nullable
    Double gamma() {
        return gamma;
    }

    @Nullable
    Integer symmetryLevel() {
        return symmetryLevel;
    }

    private record FunctionEntry(String name, double weight) {
        WeightedVariation toVariation() {
            return new WeightedVariation(Variation.parse(name), weight);
        }
    }
}
