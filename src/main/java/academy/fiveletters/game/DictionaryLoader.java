package academy.fiveletters.game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class DictionaryLoader {

    private static final String DEFAULT_RESOURCE = "/dictionary.txt";
    private static final String COMMENT_PREFIX = "#";

    private DictionaryLoader() {}

    public static Dictionary loadDefault() {
        return load(DEFAULT_RESOURCE);
    }

    public static Dictionary load(String resource) {
        InputStream stream = DictionaryLoader.class.getResourceAsStream(resource);
        if (stream == null) {
            throw new IllegalStateException("Словарь не найден: " + resource);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return new Dictionary(reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith(COMMENT_PREFIX))
                    .toList());
        } catch (IOException e) {
            throw new UncheckedIOException("Не прочитать словарь: " + resource, e);
        }
    }
}
