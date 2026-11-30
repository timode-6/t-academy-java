package academy.moodcover.render;

import java.util.Locale;

public enum Palette {
    WARM,
    COLD,
    NEON,
    PASTEL,
    MONO;

    public static Palette parse(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название палитры (palette) не должно быть пустым");
        }

        try {
            return Palette.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Неизвестная палитра (palette): " + name, exception);
        }
    }
}
