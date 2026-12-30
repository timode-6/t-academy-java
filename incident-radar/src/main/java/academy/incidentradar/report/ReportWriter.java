package academy.incidentradar.report;

import academy.incidentradar.LogAnalyzer.AnalysisResult;
import academy.incidentradar.stats.Statistics;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public class ReportWriter {

    private final PrintStream output;

    public ReportWriter() {
        this(System.out);
    }

    public ReportWriter(PrintStream output) {
        this.output = Objects.requireNonNull(output);
    }

    public void write(Statistics statistics, List<String> files, OutputFormat outputFormat, @Nullable Path outputPath)
            throws IOException {

        writeReport(ReportData.from(statistics, files), outputFormat, outputPath);
    }

    public void write(AnalysisResult result, List<String> files, OutputFormat outputFormat, @Nullable Path outputPath)
            throws IOException {

        writeReport(ReportData.from(result, files), outputFormat, outputPath);
    }

    private void writeReport(ReportData reportData, OutputFormat outputFormat, @Nullable Path outputPath)
            throws IOException {

        ReportGenerator generator =
                switch (outputFormat) {
                    case JSON -> new JsonReportGenerator();
                    case MARKDOWN -> new MarkdownReportGenerator();
                    case ADOC -> new AdocReportGenerator();
                };

        String report = generator.generate(reportData);
        if (outputPath == null) {
            output.println(report);
        } else {
            try {
                Files.writeString(outputPath, report, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            } catch (FileAlreadyExistsException exception) {
                throw exception;
            } catch (IOException exception) {
                throw new IOException(
                        "Не удалось записать отчет в файл: " + outputPath
                                + ". Причина: " + exception.getClass().getSimpleName()
                                + (exception.getMessage() == null ? "" : " - " + exception.getMessage()),
                        exception);
            }
        }
    }
}
