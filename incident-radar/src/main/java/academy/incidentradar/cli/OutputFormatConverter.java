package academy.incidentradar.cli;

import academy.incidentradar.report.OutputFormat;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.TypeConversionException;

public class OutputFormatConverter implements ITypeConverter<OutputFormat> {

    @Override
    public OutputFormat convert(String value) {
        try {
            return OutputFormat.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            String supportedFormats = Arrays.stream(OutputFormat.values())
                    .map(format -> format.name().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining(", "));

            throw new TypeConversionException(
                    "Ожидалось одно из значений [" + supportedFormats + "], но получено: " + value);
        }
    }
}
