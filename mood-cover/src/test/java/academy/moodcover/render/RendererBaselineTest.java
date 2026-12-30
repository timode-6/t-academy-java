package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.moodcover.support.RenderFixtures;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.SplittableRandom;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RendererBaselineTest {

    private static final int WIDTH = 160;
    private static final int HEIGHT = 120;
    private static final long ITERATIONS = 20_000L;
    private static final long CONFIG_SEED = 5L;
    private static final long RANDOM_SEED = 12345L;

    @Test
    @DisplayName("Сохраняет исходные пиксели однопоточного рендера")
    void preservesSingleThreadPixelBaseline() {
        RenderConfig config = new RenderConfig(
                WIDTH,
                HEIGHT,
                ITERATIONS,
                CONFIG_SEED,
                java.nio.file.Path.of("baseline.png"),
                RenderFixtures.sierpinskiAffines(),
                RenderFixtures.defaultVariations(),
                Palette.WARM,
                1);

        FractalRenderer renderer = new FractalRenderer();

        BufferedImage seededImage = renderer.render(config);
        BufferedImage suppliedRandomImage = renderer.render(config, new SplittableRandom(RANDOM_SEED));

        assertEquals("3598fe6b1f98e8c8ff0026c89f198ebeed77dd177107d0287fa6aa05c22e8853", hash(seededImage));

        assertEquals("97a9dfad57873b75f770f5e61940175bf905e4f3997e4ac39dc84b822ecf724b", hash(suppliedRandomImage));
    }

    private String hash(BufferedImage image) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            ByteBuffer dimensions = ByteBuffer.allocate(8);
            dimensions.putInt(image.getWidth());
            dimensions.putInt(image.getHeight());
            digest.update(dimensions.array());

            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int rgb = image.getRGB(x, y) & 0xFFFFFF;

                    digest.update((byte) (rgb >>> 16));
                    digest.update((byte) (rgb >>> 8));
                    digest.update((byte) rgb);
                }
            }

            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
