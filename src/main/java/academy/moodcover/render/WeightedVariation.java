package academy.moodcover.render;

import java.util.Locale;

public record WeightedVariation(Variation variation, double weight) {

    public WeightedVariation {
        if (variation == null) {
            throw new IllegalArgumentException("Вариация не должна быть null");
        }

        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Вес должен быть конечным положительным числом");
        }
    }

    public static WeightedVariation parse(String name, double weight) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название вариации не должно быть пустым");
        }

        Variation variation;
        try {
            variation = Variation.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("unknown transformation: " + name, exception);
        }
        return new WeightedVariation(variation, weight);
    }
}
