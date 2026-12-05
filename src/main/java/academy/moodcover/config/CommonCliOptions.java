package academy.moodcover.config;

import java.nio.file.Path;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Option;

/** Параметры командной строки; отсутствующие значения остаются null. */
final class CommonCliOptions {

    @Option(names = "--width", description = "Ширина изображения в пикселях")
    private @Nullable Integer width;

    @Option(names = "--height", description = "Высота изображения в пикселях")
    private @Nullable Integer height;

    @Option(names = "--iterations", description = "Количество итераций алгоритма Chaos Game")
    private @Nullable Long iterations;

    @Option(names = "--seed", description = "Начальное значение генератора случайных чисел")
    private @Nullable Long seed;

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
    String preset() {
        return preset;
    }

    @Nullable
    String palette() {
        return palette;
    }

    @Nullable
    String functions() {
        return functions;
    }

    @Nullable
    String affineParams() {
        return affineParams;
    }

    @Nullable
    Path configPath() {
        return configPath;
    }
}
