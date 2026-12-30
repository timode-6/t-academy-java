package academy.incidentradar.report;

/** Поддерживаемые форматы отчёта */
public enum OutputFormat {
    JSON("json"),
    MARKDOWN("md"),
    ADOC("adoc");

    private final String extension;

    OutputFormat(String extension) {
        this.extension = extension;
    }

    public String extension() {
        return extension;
    }
}
