package academy.cashbackmerge.simulation;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Отчёт симуляции в HTML. Те же данные, что в {@link ReportView}, плюс полоски у распределений и шкала
 * бизнес-ограничения. Здесь нечего экранировать, тк в отчёт попадают только числа и строки из кода
 */
public final class HtmlReportView {

    private static final String HEAD = """
            <!DOCTYPE html>
            <html lang="ru">
            <head>
            <meta charset="UTF-8">
            <title>Отчёт симуляции</title>
            <style>
              body { font-family: sans-serif; max-width: 900px; margin: 2em auto; padding: 0 1em; }
              table { border-collapse: collapse; margin: 1em 0; }
              th, td { border: 1px solid #ccc; padding: 4px 12px; text-align: left; }
              .bar { width: 300px; }
              .fill { height: 14px; background: #4a78c2; }
              .scale { position: relative; max-width: 600px; height: 18px; background: #e5e5e5; }
              .scale .fill { height: 100%; }
              .limit { position: absolute; top: -6px; bottom: -6px; width: 3px; background: #c62828; }
              .OK { color: #1b7f3a; font-weight: bold; }
              .FAILED { color: #c62828; font-weight: bold; }
            </style>
            </head>
            <body>
            <h1>Отчёт симуляции</h1>
            """;

    private HtmlReportView() {}

    /** Страница целиком */
    public static String render(SimulationReport report) {
        StringBuilder html = new StringBuilder(HEAD);

        html.append("<table>\n");
        row(html, "Игроков", report.players());
        row(
                html,
                "Размер поля",
                report.config().boardSize() + "x" + report.config().boardSize());
        row(html, "Лимит ходов", report.config().movesLimit());
        row(html, "Seed", report.seed());
        row(html, "Стратегия", report.strategy().name().toLowerCase(Locale.ROOT));
        row(html, "Средний score", report.averageScore());
        row(html, "Максимальный score", report.maxScore());
        html.append("</table>\n");

        distributionTable(html, "Распределение максимальных плиток", "Плитка");
        report.maxTileCounts().forEach((tile, count) -> distributionRow(html, tile + "%", count, report));
        html.append("</table>\n");

        distributionTable(html, "Распределение наград", "Награда");
        report.rewardCounts().forEach((reward, count) -> distributionRow(html, reward, count, report));
        html.append("</table>\n");

        html.append("<h2>Бизнес-ограничение</h2>\n<table>\n");
        row(html, "Максимальная награда", "плитка от " + report.config().maxRewardCashback() + "%");
        row(html, "Игроков с максимальной наградой", report.maxRewardPlayers() + " из " + report.players());
        row(html, "Доля игроков с максимальной наградой", report.maxRewardRate());
        row(html, "Допустимая доля", report.config().maxRewardAllowedRate());
        html.append("<tr><td>Статус</td><td class=\"%s\">%s</td></tr>\n</table>\n"
                .formatted(report.status(), report.status()));
        html.append(scale(report.maxRewardRate(), report.config().maxRewardAllowedRate()));

        return html.append("</body>\n</html>\n").toString();
    }

    /** Строка таблицы параметров. BigDecimal без экспоненты, как и в md-отчёте */
    private static void row(StringBuilder html, String name, Object value) {
        String text = value instanceof BigDecimal number ? number.toPlainString() : String.valueOf(value);
        html.append("<tr><td>%s</td><td>%s</td></tr>\n".formatted(name, text));
    }

    /** Заголовок раздела и шапка таблицы распределения */
    private static void distributionTable(StringBuilder html, String title, String valueHeader) {
        html.append("<h2>%s</h2>\n<table>\n<tr><th>%s</th><th>Игроков</th><th>Доля</th><th></th></tr>\n"
                .formatted(title, valueHeader));
    }

    /** Строка распределения */
    private static void distributionRow(StringBuilder html, Object value, long count, SimulationReport report) {
        BigDecimal share = report.share(count);
        html.append("<tr><td>%s</td><td>%s</td><td>%s</td><td class=\"bar\">%s</td></tr>\n"
                .formatted(value, count, share.toPlainString(), fill(share)));
    }

    /** Шкала от 0 до 100% */
    private static String scale(BigDecimal actual, BigDecimal allowed) {
        return """
                <div class="scale">%s<div class="limit" style="left: %s"></div></div>
                <p>Полоса - доля игроков с максимальной наградой, красная черта - допустимая доля</p>
                """.formatted(fill(actual), percent(allowed));
    }

    /** Закрашенная часть полоски, ширина в процентах */
    private static String fill(BigDecimal share) {
        return "<div class=\"fill\" style=\"width: %s\"></div>".formatted(percent(share));
    }

    /** Доля в процентах для CSS */
    private static String percent(BigDecimal share) {
        return share.movePointRight(2).toPlainString() + "%";
    }
}
