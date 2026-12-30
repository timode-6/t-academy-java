package academy.incidentradar.source;

public class InputSourceDetector {

    public InputSourceType detect(String value) {
        if (value.startsWith("http://") || value.startsWith("https://")) {
            return InputSourceType.URL;
        }

        if (value.contains("*") || value.contains("?") || value.contains("[") || value.contains("{")) {
            return InputSourceType.GLOB;
        }

        return InputSourceType.LOCAL_FILE;
    }
}
