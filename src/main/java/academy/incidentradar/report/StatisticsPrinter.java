package academy.incidentradar.report;

import academy.incidentradar.stats.Statistics;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Objects;

public class StatisticsPrinter {

    private final PrintStream output;

    public StatisticsPrinter(PrintStream output) {
        this.output = Objects.requireNonNull(output);
    }

    public void print(Statistics statistics) {
        Objects.requireNonNull(statistics);

        output.println("Статистика запросов:");
        output.printf("Всего запросов: %d%n", statistics.getTotalRequests());

        output.println("\nКоличество ответов по HTTP-кодам:");
        statistics.getResponseCodes().forEach((code, count) -> output.printf("%d: %d%n", code, count));

        output.println("\nТоп-10 запрашиваемых ресурсов:");
        statistics
                .getTopResources()
                .forEach(resource -> output.printf("%s: %d%n", resource.resource(), resource.count()));

        output.println("\nРазмеры ответов:");
        output.printf(
                Locale.ROOT,
                "Средний размер: %.2f байт%n",
                statistics.getAverageResponseSize().orElse(0.0));
        output.printf(
                "Максимальный размер: %d байт%n",
                statistics.getMaxResponseSize().orElse(0));
        output.printf(
                "95-й перцентиль (p95): %d байт%n",
                statistics.getP95ResponseSize().orElse(0));
    }
}
