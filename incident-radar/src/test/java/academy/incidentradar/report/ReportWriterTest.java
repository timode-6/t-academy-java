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

    @Test
    void doesNotOverwriteExistingFile() throws IOException {
        Path outputPath = tempDir.resolve("report.md");
        java.nio.file.Files.writeString(outputPath, "existing content");

        ReportWriter writer = new ReportWriter();

        assertThatThrownBy(
                        () -> writer.write(new Statistics(), List.of("sample.log"), OutputFormat.MARKDOWN, outputPath))
                .isInstanceOf(java.nio.file.FileAlreadyExistsException.class);

        assertThat(java.nio.file.Files.readString(outputPath)).isEqualTo("existing content");
    }

    @Test
    void writesComparisonReportToFile() throws IOException {
        Path outputPath = tempDir.resolve("comparison.md");

        Statistics main = new Statistics();
        Statistics comparison = new Statistics();

        var result = new academy.incidentradar.LogAnalyzer.AnalysisResult(main, comparison);

        ReportWriter writer = new ReportWriter();
        writer.write(result, List.of("sample.log"), OutputFormat.MARKDOWN, outputPath);

        String output = java.nio.file.Files.readString(outputPath);

        assertThat(output).contains("# Отчет Incident Radar").contains("Сравнение периодов");
    }
}
