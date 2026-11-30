package academy.moodcover.config;

import academy.moodcover.render.Palette;
import academy.moodcover.render.Preset;

record PresetDefaults(int width, int height, long iterations, Palette palette) {

    private static final PresetDefaults CHILL = new PresetDefaults(1920, 1080, 2500, Palette.WARM);
    private static final PresetDefaults ENERGY = new PresetDefaults(1920, 1080, 8000, Palette.NEON);
    private static final PresetDefaults FOCUS = new PresetDefaults(1280, 720, 5000, Palette.COLD);
    private static final PresetDefaults PARTY = new PresetDefaults(1080, 1080, 10000, Palette.PASTEL);

    static PresetDefaults forPreset(Preset preset) {
        return switch (preset) {
            case CHILL -> CHILL;
            case ENERGY -> ENERGY;
            case FOCUS -> FOCUS;
            case PARTY -> PARTY;
        };
    }
}
