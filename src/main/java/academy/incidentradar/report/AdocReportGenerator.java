package academy.incidentradar.report;

public class AdocReportGenerator implements ReportGenerator {

    private final ReportContentBuilder contentBuilder = new ReportContentBuilder();

    @Override
    public String generate(ReportData data) {
        ReportContent content = contentBuilder.build(data);
        StringBuilder report = new StringBuilder();

        report.append("= ").append(content.title()).append("\n\n");

        for (ReportContent.Section section : content.sections()) {
            appendSection(report, section);
        }

        return report.toString();
    }

    private void appendSection(StringBuilder report, ReportContent.Section section) {
        report.append("=".repeat(section.level() + 1))
                .append(" ")
                .append(section.title())
                .append("\n\n");

        for (ReportContent.Table table : section.tables()) {
            appendTable(report, table);
        }
    }

    private void appendTable(StringBuilder report, ReportContent.Table table) {
        report.append("[cols=\"")
                .append("1,".repeat(table.headers().size() - 1))
                .append("1\", options=\"header\"]\n");
        report.append("|===\n");

        appendRow(report, table.headers());

        for (var row : table.rows()) {
            appendRow(report, row);
        }

        report.append("|===\n\n");
    }

    private void appendRow(StringBuilder report, java.util.List<String> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                report.append(" ");
            }

            report.append("| ").append(escapeAdoc(cells.get(i)));
        }

        report.append("\n");
    }

    private String escapeAdoc(String value) {
        return value.replace("|", "{vbar}");
    }
}
