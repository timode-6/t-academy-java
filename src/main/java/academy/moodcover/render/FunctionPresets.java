package academy.moodcover.render;

import java.util.List;

public final class FunctionPresets {

    private static final double HALF = 0.5;
    private static final double QUARTER = 0.25;
    private static final double TRIANGLE_HEIGHT = Math.sqrt(3.0) / 4.0;

    private static final double ENERGY_SCALE = 0.6;
    private static final double ENERGY_OFFSET = 0.2;
    private static final double ENERGY_SECOND_OFFSET = 0.4;

    private static final double FOCUS_SCALE = 0.45;
    private static final double FOCUS_ANGLE = Math.PI / 3.0;
    private static final double FOCUS_CENTER_LEFT_X = -0.5;
    private static final double FOCUS_CENTER_RIGHT_X = 0.5;
    private static final double FOCUS_CENTER_UPPER_Y = -0.25;
    private static final double FOCUS_CENTER_LOWER_Y = 0.5;

    private static final double PARTY_FIRST_SCALE = 0.65;
    private static final double PARTY_SECOND_SCALE = 0.55;
    private static final double PARTY_ANGLE = 2.0 * Math.PI / 3.0;
    private static final double PARTY_CENTER_LEFT_X = -0.6;
    private static final double PARTY_CENTER_RIGHT_X = 0.6;
    private static final double PARTY_CENTER_UPPER_Y = -0.3;
    private static final double PARTY_CENTER_LOWER_Y = 0.6;

    private static final double CHILL_SINUSOIDAL_WEIGHT = 0.4;
    private static final double ENERGY_HORSESHOE_WEIGHT = 0.7;
    private static final double FOCUS_SPHERICAL_WEIGHT = 0.3;
    private static final double PARTY_DISK_WEIGHT = 0.8;
    private static final double PARTY_POLAR_WEIGHT = 0.5;

    private FunctionPresets() {}

    private static List<AffineTransform> sierpinskiAffines() {
        return List.of(
                new AffineTransform(HALF, 0, 0, 0, HALF, 0),
                new AffineTransform(HALF, 0, HALF, 0, HALF, 0),
                new AffineTransform(HALF, 0, QUARTER, 0, HALF, TRIANGLE_HEIGHT));
    }

    public static List<AffineTransform> affines(Preset preset) {
        if (preset == null) {
            throw new IllegalArgumentException("Пресет не должен быть null");
        }

        return switch (preset) {
            case CHILL -> sierpinskiAffines();

            case ENERGY ->
                List.of(
                        new AffineTransform(ENERGY_SCALE, 0, ENERGY_OFFSET, 0, ENERGY_SCALE, ENERGY_OFFSET),
                        new AffineTransform(ENERGY_SCALE, 0, ENERGY_SECOND_OFFSET, 0, ENERGY_SCALE, ENERGY_OFFSET),
                        new AffineTransform(ENERGY_SCALE, 0, ENERGY_OFFSET, 0, ENERGY_SCALE, ENERGY_SECOND_OFFSET));

            case FOCUS ->
                List.of(
                        similarity(FOCUS_SCALE, 0, FOCUS_CENTER_LEFT_X, FOCUS_CENTER_UPPER_Y),
                        similarity(FOCUS_SCALE, FOCUS_ANGLE, FOCUS_CENTER_RIGHT_X, FOCUS_CENTER_UPPER_Y),
                        similarity(FOCUS_SCALE, -FOCUS_ANGLE, 0, FOCUS_CENTER_LOWER_Y));

            case PARTY ->
                List.of(
                        similarity(PARTY_FIRST_SCALE, 0, PARTY_CENTER_LEFT_X, PARTY_CENTER_UPPER_Y),
                        similarity(PARTY_SECOND_SCALE, PARTY_ANGLE, PARTY_CENTER_RIGHT_X, PARTY_CENTER_UPPER_Y),
                        similarity(PARTY_SECOND_SCALE, -PARTY_ANGLE, 0, PARTY_CENTER_LOWER_Y));
        };
    }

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

    public static List<WeightedVariation> variations(Preset preset) {
        if (preset == null) {
            throw new IllegalArgumentException("Пресет не должен быть null");
        }

        return switch (preset) {
            case CHILL ->
                List.of(
                        new WeightedVariation(Variation.LINEAR, 1.0),
                        new WeightedVariation(Variation.SINUSOIDAL, CHILL_SINUSOIDAL_WEIGHT));

            case ENERGY ->
                List.of(
                        new WeightedVariation(Variation.SWIRL, 1.0),
                        new WeightedVariation(Variation.HORSESHOE, ENERGY_HORSESHOE_WEIGHT));

            case FOCUS ->
                List.of(
                        new WeightedVariation(Variation.LINEAR, 1.0),
                        new WeightedVariation(Variation.SPHERICAL, FOCUS_SPHERICAL_WEIGHT));

            case PARTY ->
                List.of(
                        new WeightedVariation(Variation.HEART, 1.0),
                        new WeightedVariation(Variation.DISK, PARTY_DISK_WEIGHT),
                        new WeightedVariation(Variation.POLAR, PARTY_POLAR_WEIGHT));
        };
    }
}
