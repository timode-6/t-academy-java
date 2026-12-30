package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.moodcover.support.ConfigTestSupport;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RendererPresetTest {

    private static final int WIDTH = 240;
    private static final int HEIGHT = 135;
    private static final long ITERATIONS = 250_000;
    private static final long SEED = 5;
    private static final double MINIMUM_LIT_FRACTION = 0.01;

    @TempDir
    Path tempDir;

    @Test
    void everyPresetProducesAVisibleFractal() {
        FractalRenderer renderer = new FractalRenderer();

        for (Preset preset : Preset.values()) {
            RenderConfig config = ConfigTestSupport.load(
                    "--preset", preset.name().toLowerCase(Locale.ROOT),
                    "--width", Integer.toString(WIDTH),
                    "--height", Integer.toString(HEIGHT),
                    "--iterations", Long.toString(ITERATIONS),
                    "--seed", Long.toString(SEED),
                    "--output",
                            tempDir.resolve(preset.name().toLowerCase(Locale.ROOT) + ".png")
                                    .toString());

            BufferedImage image = renderer.render(config);
            int litPixels = countLitPixels(image);
            double litFraction = (double) litPixels / (WIDTH * HEIGHT);

            assertTrue(
                    litFraction >= MINIMUM_LIT_FRACTION,
                    () -> preset + " закрасил только " + litPixels + " пикселей из " + (WIDTH * HEIGHT));
        }
    }

    private int countLitPixels(BufferedImage image) {
        int litPixels = 0;

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0x00FFFFFF) != 0) {
                    litPixels++;
                }
            }
        }

        return litPixels;
    }
}
