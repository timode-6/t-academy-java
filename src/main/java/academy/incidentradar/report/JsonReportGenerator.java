package academy.incidentradar.report;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonReportGenerator implements ReportGenerator {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String generate(ReportData report) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(report);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Не удалось сформировать JSON-отчет", exception);
        }
    }
}
