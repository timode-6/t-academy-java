package academy.incidentradar.source;

import java.nio.file.Path;
import java.util.Locale;

public final class InputFileValidator {

    private InputFileValidator() {}

    public static void validateExtension(Path file) throws InvalidInputException {
        String fileName = file.getFileName().toString().toLowerCase(Locale.ROOT);

        if (!fileName.endsWith(".log") && !fileName.endsWith(".txt")) {
            throw new InvalidInputException("Входной файл должен иметь расширение .log или .txt: " + file);
        }
    }
}
