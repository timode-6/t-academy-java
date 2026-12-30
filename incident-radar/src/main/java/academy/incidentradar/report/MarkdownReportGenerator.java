package academy.incidentradar.report;

public class MarkdownReportGenerator implements ReportGenerator {

    private final ReportContentBuilder contentBuilder = new ReportContentBuilder();

    @Override
    public String generate(ReportData data) {
        ReportContent content = contentBuilder.build(data);
        StringBuilder report = new StringBuilder();

        report.append("# ").append(content.title()).append("\n\n");

        for (ReportContent.Section section : content.sections()) {
            appendSection(report, section);
        }

        return report.toString();
    }

    private void appendSection(StringBuilder report, ReportContent.Section section) {
        report.append("#".repeat(section.level()))
                .append(" ")
                .append(section.title())
                .append("\n\n");

        for (ReportContent.Table table : section.tables()) {
            appendTable(report, table);
        }
    }

    private void appendTable(StringBuilder report, ReportContent.Table table) {
        appendRow(report, table.headers());
        appendSeparator(report, table.headers().size());

        for (var row : table.rows()) {
            appendRow(report, row);
        }

        report.append("\n");
    }

    private void appendRow(StringBuilder report, java.util.List<String> cells) {
        report.append("|");

        for (String cell : cells) {
            report.append(" ").append(escapeMarkdown(cell)).append(" |");
        }

        report.append("\n");
    }

    private void appendSeparator(StringBuilder report, int columnCount) {
        report.append("|");

        for (int column = 0; column < columnCount; column++) {
            report.append(column == 0 ? "---|" : "---:|");
        }

        report.append("\n");
    }

    private String escapeMarkdown(String value) {
        return value.replace("|", "\\|");
    }
}
