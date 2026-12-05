package academy.moodcover.config;

import java.nio.file.Path;
import java.util.List;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Option;

/** Параметры командной строки для измерения производительности. */
@Command(
        name = "benchmark",
        mixinStandardHelpOptions = true,
        description = "Сравнение производительности рендеринга при разном количестве потоков.")
public final class BenchmarkOptions {

    @Mixin
    private CommonCliOptions common = new CommonCliOptions();

    @Option(
            names = "--threads",
            defaultValue = "1,2,4,8",
            description = "Количество потоков через запятую; список должен содержать 1")
    private String threads = "1,2,4,8";

    @Option(names = "--output", defaultValue = "benchmark.txt", description = "Путь к текстовому отчёту benchmark")
    private Path output = Path.of("benchmark.txt");

    CommonCliOptions common() {
        return common;
    }

    public List<Integer> threadCounts() {
        return CliValueParser.parseThreadCounts(threads);
    }

    public Path output() {
        return output;
    }
}
