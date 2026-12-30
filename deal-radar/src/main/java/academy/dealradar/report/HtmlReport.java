package academy.dealradar.report;

import academy.dealradar.domain.Alert;
import academy.dealradar.domain.Offer;
import academy.dealradar.domain.ProviderError;

final class HtmlReport {

    private static final String HEAD = """
            <!doctype html>
            <html lang="ru"><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Deal Radar — сравнение цен</title>
            <style>
            *{box-sizing:border-box}
            body{margin:0;background:#f2f5f5;color:#142e36;font:16px/1.5 system-ui,sans-serif}
            main{max-width:1080px;padding:32px 16px;margin:auto}
            header{background:#12333d;color:#eefafa;padding:26px 30px;border-radius:16px}
            header strong{color:#74e6bd;letter-spacing:2px}
            h1,h2,p{margin:6px 0}
            h1{font-size:clamp(24px,4vw,36px)}
            time,small{font-size:14px}
            time{color:#c3d8df}
            article{margin-top:22px;background:white;border:1px solid #dfe6e7;border-radius:16px;padding:22px}
            h2{display:flex;flex-wrap:wrap;gap:12px;align-items:center;font-size:21px}
            h2 span{border-radius:8px;font-size:12px;padding:3px 9px;background:#d6f5ea;color:#075b43}
            .DEGRADED{background:#fff0d5;color:#854608}
            .FAILED,.error{background:#ffebea;color:#94251a}
            .price{font-size:22px;font-weight:650;color:#086247;font-variant-numeric:tabular-nums}
            .scroll{overflow-x:auto;margin:18px 0 8px}
            table{width:100%;border-collapse:collapse;font-size:14px;text-align:left}
            th,td{padding:10px;border-bottom:1px solid #e6eceb;vertical-align:top}
            th{color:#51646a;font-size:13px}
            td:nth-child(3){white-space:nowrap;font-variant-numeric:tabular-nums}
            small{display:block;color:#52666b;font-size:12px;overflow-wrap:anywhere;max-width:32em}
            .winner,.alert{background:#e8faf3;color:#0a5d44}
            .alert,.error{padding:8px 12px;border-radius:6px;overflow-wrap:anywhere}
            h2,p{overflow-wrap:anywhere}
            </style></head><body><main>
            <header><strong>DEAL RADAR</strong><h1>Сравнение цен</h1>
            """;

    private HtmlReport() {}

    static String render(RunReport report) {
        StringBuilder html = new StringBuilder(HEAD);

        html.append("<time>Начало проверки · ").append(report.generatedAt()).append("</time></header>");

        for (ProductReport product : report.products()) {
            appendProduct(html, product);
        }

        return html.append("</main></body></html>\n").toString();
    }

    private static void appendProduct(StringBuilder html, ProductReport product) {

        html.append("<article><h2>")
                .append(escape(product.productId()))
                .append(" <span class=\"")
                .append(product.status())
                .append("\">")
                .append(product.status())
                .append("</span></h2>");

        Offer best = product.bestOffer();

        if (best == null) {
            html.append("<p>Нет доступного предложения в выбранной валюте.</p>");
        } else {
            html.append("<p>Лучшее предложение · ")
                    .append(escape(best.providerId()))
                    .append("</p><div class=\"price\">")
                    .append(escape(best.price().format()))
                    .append("</div>");
        }

        if (!product.offers().isEmpty()) {
            html.append("<div class=\"scroll\"><table><thead><tr>"
                    + "<th>Провайдер</th><th>Товар</th>"
                    + "<th>Цена</th><th>В наличии</th>"
                    + "<th>Доставка, дней</th></tr></thead><tbody>");

            for (Offer offer : product.offers()) {
                appendOffer(html, offer, offer.equals(best));
            }

            html.append("</tbody></table></div>");
        }

        for (Alert alert : product.alerts()) {
            html.append("<p class=\"alert\">")
                    .append(alert.type().code())
                    .append(" · ")
                    .append(escape(alert.providerId()))
                    .append(" · ")
                    .append(escape(alert.price().format()))
                    .append("</p>");
        }

        for (ProviderError error : product.providerErrors()) {
            html.append("<p class=\"error\">")
                    .append(escape(error.providerId()))
                    .append(" · ")
                    .append(escape(error.reason()));

            if (error.statusCode() != null) {
                html.append(" (HTTP ").append(error.statusCode()).append(")");
            }

            html.append("</p>");
        }

        html.append("</article>\n");
    }

    private static void appendOffer(StringBuilder html, Offer offer, boolean winner) {

        html.append(winner ? "<tr class=\"winner\">" : "<tr>")
                .append("<td>")
                .append(escape(offer.providerId()))
                .append("</td><td>")
                .append(escape(offer.title()))
                .append("<small>")
                .append(escape(offer.url()))
                .append("</small></td><td>")
                .append(escape(offer.price().format()))
                .append("</td><td>")
                .append(offer.available() ? "Да" : "Нет")
                .append("</td><td>")
                .append(offer.deliveryDays())
                .append("</td></tr>");
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
