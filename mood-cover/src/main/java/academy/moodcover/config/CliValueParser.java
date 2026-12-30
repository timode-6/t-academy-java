package academy.moodcover.config;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Variation;
import academy.moodcover.render.WeightedVariation;
import java.util.ArrayList;
import java.util.List;

/** Разбирает составные строковые параметры CLI. */
final class CliValueParser {

    private static final int AFFINE_COEFFICIENTS = 6;

    private CliValueParser() {}

    static List<WeightedVariation> parseFunctions(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Список вариаций (functions) не должен быть пустым");
        }
        List<WeightedVariation> result = new ArrayList<>();
        for (String item : value.split(",", -1)) {
            String[] pair = item.split(":", -1);
            if (pair.length != 2 || pair[0].isBlank()) {
                throw new IllegalArgumentException("Параметр functions должен содержать пары имя:вес: " + item);
            }
            result.add(new WeightedVariation(Variation.parse(pair[0]), parseNumber(pair[1], "functions.weight")));
        }
        return List.copyOf(result);
    }

    static List<AffineTransform> parseAffines(String value) {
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

    @SuppressWarnings("checkstyle:MagicNumber") // Индексы соответствуют коэффициентам a,b,c,d,e,f.
    private static AffineTransform toAffine(double[] c) {
        return new AffineTransform(c[0], c[1], c[2], c[3], c[4], c[5]);
    }

    static List<Integer> parseThreadCounts(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Список потоков не должен быть пустым");
        }

        List<Integer> result = new ArrayList<>();

        for (String item : value.split(",", -1)) {
            int threads;

            try {
                threads = Integer.parseInt(item.trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Количество потоков должно быть целым числом: " + item, exception);
            }

            RenderConfig.validateThreads(threads);

            if (result.contains(threads)) {
                throw new IllegalArgumentException("Количество потоков не должно повторяться: " + threads);
            }

            result.add(threads);
        }

        if (!result.contains(1)) {
            throw new IllegalArgumentException("Список потоков должен содержать 1 для расчёта speedup");
        }

        return List.copyOf(result);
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
