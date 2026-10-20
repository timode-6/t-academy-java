package academy.cashbackmerge.simulation;

import java.math.BigDecimal;
import java.util.Locale;

/** Отчёт симуляции в md расширении */
public final class ReportView {

    private ReportView() {}

    /** Отчёт целиком */
    public static String render(SimulationReport report) {
        StringBuilder text = new StringBuilder("# Отчёт симуляции\n");

        table(text, "Параметр", "Значение");
        row(text, "Игроков", report.players());
        row(
                text,
                "Размер поля",
                report.config().boardSize() + "x" + report.config().boardSize());
        row(text, "Лимит ходов", report.config().movesLimit());
        row(text, "Seed", report.seed());
        row(text, "Стратегия", report.strategy().name().toLowerCase(Locale.ROOT));
        row(text, "Средний score", report.averageScore());
        row(text, "Максимальный score", report.maxScore());

        text.append("\n## Распределение максимальных плиток\n");
        table(text, "Плитка", "Игроков", "Доля");
        report.maxTileCounts().forEach((tile, count) -> row(text, tile + "%", count, report.share(count)));

        text.append("\n## Распределение наград\n");
        table(text, "Награда", "Игроков", "Доля");
        report.rewardCounts().forEach((reward, count) -> row(text, reward, count, report.share(count)));

        text.append("\n## Бизнес-ограничение\n");
        table(text, "Параметр", "Значение");
        row(text, "Максимальная награда", "плитка от " + report.config().maxRewardCashback() + "%");
        row(text, "Игроков с максимальной наградой", report.maxRewardPlayers() + " из " + report.players());
        row(text, "Доля игроков с максимальной наградой", report.maxRewardRate());
        row(text, "Допустимая доля", report.config().maxRewardAllowedRate());
        row(text, "Статус", report.status());
        return text.toString();
    }

    private static void table(StringBuilder text, String... headers) {
        text.append('\n');
        row(text, (Object[]) headers);
        text.append('|').append("---|".repeat(headers.length)).append('\n');
    }

    private static void row(StringBuilder text, Object... cells) {
        text.append('|');
        for (Object cell : cells) {
            String value = cell instanceof BigDecimal number ? number.toPlainString() : String.valueOf(cell);
            text.append(' ').append(value).append(" |");
        }
        text.append('\n');
    }
}
