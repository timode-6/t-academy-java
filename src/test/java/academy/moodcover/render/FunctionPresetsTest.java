package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FunctionPresetsTest {

    @Test
    @DisplayName("Каждый пресет содержит аффинные преобразования")
    void everyPresetHasAffines() {
        for (Preset preset : Preset.values()) {
            List<AffineTransform> affines = FunctionPresets.affines(preset);

            assertNotNull(affines);
            assertTrue(!affines.isEmpty());
            assertTrue(affines.size() >= 2);
        }
    }

    @Test
    @DisplayName("Каждый пресет содержит корректные вариации")
    void everyPresetHasValidVariations() {
        for (Preset preset : Preset.values()) {
            List<WeightedVariation> variations = FunctionPresets.variations(preset);

            assertNotNull(variations);
            assertTrue(!variations.isEmpty());

            for (WeightedVariation variation : variations) {
                assertNotNull(variation);
                assertNotNull(variation.variation());
                assertTrue(variation.weight() > 0);
            }
        }
    }

    @Test
    @DisplayName("Отклоняет null вместо пресета при получении преобразований")
    void rejectsNullPresetForAffines() {
        assertThrows(IllegalArgumentException.class, () -> FunctionPresets.affines(null));
    }

    @Test
    @DisplayName("Отклоняет null вместо пресета при получении вариаций")
    void rejectsNullPresetForVariations() {
        assertThrows(IllegalArgumentException.class, () -> FunctionPresets.variations(null));
    }

    @Test
    @DisplayName("Разбирает названия пресетов без учёта регистра")
    void parsesPresetNames() {
        assertTrue(Preset.parse("chill") == Preset.CHILL);
        assertTrue(Preset.parse("ENERGY") == Preset.ENERGY);
        assertTrue(Preset.parse(" Focus ") == Preset.FOCUS);
        assertTrue(Preset.parse("party") == Preset.PARTY);
    }

    @Test
    @DisplayName("Отклоняет неизвестное название пресета")
    void rejectsUnknownPreset() {
        assertThrows(IllegalArgumentException.class, () -> Preset.parse("unknown"));
    }

    @Test
    @DisplayName("Отклоняет пустое название пресета")
    void rejectsBlankPreset() {
        assertThrows(IllegalArgumentException.class, () -> Preset.parse(" "));
    }

    @Test
    @DisplayName("Отклоняет null вместо названия пресета")
    void rejectsNullPresetName() {
        assertThrows(IllegalArgumentException.class, () -> Preset.parse(null));
    }
}
