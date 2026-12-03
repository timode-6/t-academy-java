package academy.moodcover.render;

import org.jspecify.annotations.Nullable;

public enum Palette {
    WARM,
    COLD,
    NEON,
    PASTEL,
    MONO;

    public static Palette parse(@Nullable String name) {
        return EnumParser.parse(Palette.class, name, "Неизвестная палитра (palette): ");
    }
}
