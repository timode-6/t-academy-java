package academy.moodcover.render;

import java.util.Locale;
import org.jspecify.annotations.Nullable;

/** Единый разбор строковых имён перечислений. */
final class EnumParser {

    private EnumParser() {}

    static <E extends Enum<E>> E parse(Class<E> type, @Nullable String name, String unknownPrefix) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название не должно быть пустым (" + type.getSimpleName() + ")");
        }

        try {
            return Enum.valueOf(type, name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(unknownPrefix + name, exception);
        }
    }
}
