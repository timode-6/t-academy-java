package academy.moodcover.render;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** Наборы параметров генерации для разных настроений. */
@SuppressWarnings({"checkstyle:MagicNumber", "ImmutableEnumChecker"}) // Параметры пресетов и неизменяемые списки.
public enum Preset {
    CHILL(
            1920,
            1080,
            2500,
            Palette.WARM,
            List.of(
                    new AffineTransform(0.5, 0, 0, 0, 0.5, 0),
                    new AffineTransform(0.5, 0, 0.5, 0, 0.5, 0),
                    new AffineTransform(0.5, 0, 0.25, 0, 0.5, Math.sqrt(3.0) / 4.0)),
            List.of(new WeightedVariation(Variation.LINEAR, 1.0), new WeightedVariation(Variation.SINUSOIDAL, 0.4))),
    ENERGY(
            1920,
            1080,
            8000,
            Palette.NEON,
            List.of(
                    new AffineTransform(0.6, 0, 0.2, 0, 0.6, 0.2),
                    new AffineTransform(0.6, 0, 0.4, 0, 0.6, 0.2),
                    new AffineTransform(0.6, 0, 0.2, 0, 0.6, 0.4)),
            List.of(new WeightedVariation(Variation.SWIRL, 1.0), new WeightedVariation(Variation.HORSESHOE, 0.7))),
    FOCUS(
            1280,
            720,
            5000,
            Palette.COLD,
            List.of(
                    similarity(0.45, 0, -0.5, -0.25),
                    similarity(0.45, Math.PI / 3.0, 0.5, -0.25),
                    similarity(0.45, -Math.PI / 3.0, 0, 0.5)),
            List.of(new WeightedVariation(Variation.LINEAR, 1.0), new WeightedVariation(Variation.SPHERICAL, 0.3))),
    PARTY(
            1080,
            1080,
            10000,
            Palette.PASTEL,
            List.of(
                    similarity(0.65, 0, -0.6, -0.3),
                    similarity(0.55, 2.0 * Math.PI / 3.0, 0.6, -0.3),
                    similarity(0.55, -2.0 * Math.PI / 3.0, 0, 0.6)),
            List.of(
                    new WeightedVariation(Variation.HEART, 1.0),
                    new WeightedVariation(Variation.DISK, 0.8),
                    new WeightedVariation(Variation.POLAR, 0.5)));

    private final int width;
    private final int height;
    private final long iterations;
    private final Palette palette;
    private final List<AffineTransform> affines;
    private final List<WeightedVariation> variations;

    Preset(
            int width,
            int height,
            long iterations,
            Palette palette,
            List<AffineTransform> affines,
            List<WeightedVariation> variations) {
        this.width = width;
        this.height = height;
        this.iterations = iterations;
        this.palette = palette;
        this.affines = List.copyOf(affines);
        this.variations = List.copyOf(variations);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public long iterations() {
        return iterations;
    }

    public Palette palette() {
        return palette;
    }

    public List<AffineTransform> affines() {
        return affines;
    }

    public List<WeightedVariation> variations() {
        return variations;
    }

    public static Preset parse(@Nullable String name) {
        return EnumParser.parse(Preset.class, name, "Неизвестный пресет (preset): ");
    }

    /** Строит преобразование подобия с заданным масштабом, углом и неподвижным центром. */
    private static AffineTransform similarity(double scale, double angle, double centerX, double centerY) {
        double cosine = Math.cos(angle);
        double sine = Math.sin(angle);
        double a = scale * cosine;
        double b = -scale * sine;
        double d = scale * sine;
        double e = scale * cosine;
        double c = (1.0 - a) * centerX - b * centerY;
        double f = -d * centerX + (1.0 - e) * centerY;
        return new AffineTransform(a, b, c, d, e, f);
    }
}
