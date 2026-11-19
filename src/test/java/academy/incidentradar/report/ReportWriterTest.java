package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.incidentradar.stats.Statistics;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void writeFailureContainsOutputPathAndContext() {
        Path outputPath = tempDir.resolve("missing/report.md");
        ReportWriter writer = new ReportWriter();

        assertThatThrownBy(
                        () -> writer.write(new Statistics(), List.of("sample.log"), OutputFormat.MARKDOWN, outputPath))
                .isInstanceOf(IOException.class)
                .hasMessageContaining(outputPath.toString())
                .hasMessageContaining("Не удалось записать отчет в файл")
                .hasMessageContaining("NoSuchFileException");
    }

    @Test
    void writesReportToProvidedPrintStream() throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (PrintStream printStream = new PrintStream(outputStream)) {
            ReportWriter writer = new ReportWriter(printStream);

            writer.write(new Statistics(), List.of("sample.log"), OutputFormat.MARKDOWN, null);
        }

        String output = outputStream.toString();

        assertThat(output).contains("# Отчет Incident Radar").contains("sample.log");
    }
}
