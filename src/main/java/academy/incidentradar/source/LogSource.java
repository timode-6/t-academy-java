package academy.incidentradar.source;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public interface LogSource {
    void readLines(Consumer<String> consumer) throws IOException;

    List<String> getFiles();
}
