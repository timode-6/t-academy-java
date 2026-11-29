package academy.moodcover.support;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.Variation;
import academy.moodcover.render.WeightedVariation;
import java.util.List;

public final class RenderFixtures {

    private RenderFixtures() {}

    public static List<AffineTransform> sierpinskiAffines() {
        return List.of(
                new AffineTransform(0.5, 0, 0, 0, 0.5, 0),
                new AffineTransform(0.5, 0, 0.5, 0, 0.5, 0),
                new AffineTransform(0.5, 0, 0.25, 0, 0.5, Math.sqrt(3.0) / 4.0));
    }

    public static List<WeightedVariation> defaultVariations() {
        return List.of(new WeightedVariation(Variation.LINEAR, 1.0));
    }
}
