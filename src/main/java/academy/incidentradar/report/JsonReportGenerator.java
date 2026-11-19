package academy.incidentradar.report;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonReportGenerator implements ReportGenerator {

    private final ObjectMapper objectMapper =
            new ObjectMapper().setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);

    @Override
    public String generate(ReportData report) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(report);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Не удалось сформировать JSON-отчет", exception);
        }
    }
}
