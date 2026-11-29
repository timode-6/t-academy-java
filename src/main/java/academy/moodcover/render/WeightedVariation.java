package academy.moodcover.render;

public record WeightedVariation(Variation variation, double weight) {

    public WeightedVariation {
        if (variation == null) {
            throw new IllegalArgumentException("Вариация не должна быть null");
        }

        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Вес должен быть конечным положительным числом");
        }
    }
}
