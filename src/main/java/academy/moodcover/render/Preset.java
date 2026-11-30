package academy.moodcover.render;

import java.util.Locale;

public enum Preset {
    CHILL,
    ENERGY,
    FOCUS,
    PARTY;

    public static Preset parse(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название пресета (preset) не должно быть пустым");
        }

        try {
            return Preset.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Неизвестный пресет (preset): " + name, exception);
        }
    }
}
