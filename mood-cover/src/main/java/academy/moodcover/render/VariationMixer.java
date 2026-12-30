package academy.moodcover.render;

import java.util.List;

public final class VariationMixer {

    private VariationMixer() {}
    /**
     * Применяет все заданные вариации к исходной точке и вычисляет взвешенное среднее полученных координат
     *
     * <p>Нормализация по сумме весов позволяет задавать относительный вклад каждой вариации без требования, чтобы сумма
     * весов была равна единице
     *
     * @param point исходная точка
     * @param variations список вариаций с соответствующими весами
     * @return точка, полученная смешиванием результатов вариаций
     * @throws IllegalArgumentException если входные параметры некорректны
     */
    public static Point apply(Point point, List<WeightedVariation> variations) {
        if (point == null) {
            throw new IllegalArgumentException("Точка не должна быть null");
        }

        if (variations == null || variations.isEmpty()) {
            throw new IllegalArgumentException("Список вариаций не должен быть пустым");
        }

        double x = 0;
        double y = 0;
        double totalWeight = 0;

        for (WeightedVariation weightedVariation : variations) {
            if (weightedVariation == null) {
                throw new IllegalArgumentException("Вариация не должна быть null");
            }

            Point result = weightedVariation.variation().apply(point);

            x += result.x() * weightedVariation.weight();
            y += result.y() * weightedVariation.weight();
            totalWeight += weightedVariation.weight();
        }

        return new Point(x / totalWeight, y / totalWeight);
    }
}
