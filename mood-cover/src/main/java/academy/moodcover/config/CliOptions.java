package academy.moodcover.config;

import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Option;

/** Параметры командной строки для генерации изображения */
@Command(
        name = "mood-cover",
        mixinStandardHelpOptions = true,
        description = "Генерация изображения фрактального пламени в формате PNG.",
        footer = "Для измерения производительности используй benchmark --help.")
public final class CliOptions {

    @Mixin
    private CommonCliOptions common = new CommonCliOptions();

    @Option(names = "--threads", description = "Количество потоков рендеринга")
    private @Nullable Integer threads;

    @Option(names = "--output", description = "Путь к выходному PNG-файлу")
    private @Nullable String output;

    @Option(names = "--batch", defaultValue = "1", description = "Количество генерируемых изображений (по умолчанию 1)")
    private int batch = 1;

    CommonCliOptions common() {
        return common;
    }

    @Nullable
    Integer threads() {
        return threads;
    }

    @Nullable
    String output() {
        return output;
    }

    public int batch() {
        if (batch <= 0) {
            throw new IllegalArgumentException("Количество изображений (batch) должно быть положительным");
        }

        return batch;
    }
}
