package academy.moodcover.mandatory.mr1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.FractalRenderer;
import academy.moodcover.render.Palette;
import academy.moodcover.render.Point;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Variation;
import academy.moodcover.support.RenderFixtures;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.SplittableRandom;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("MR1. Рендерер")
class RendererTest {

    private static final double EPSILON = 1e-9;

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Аффинное преобразование считается по формуле на известных числах")
    void affineTransformMatchesFormula() {
        AffineTransform transform = new AffineTransform(1, 2, 3, 4, 5, 6);

        Point result = transform.apply(new Point(1, -1));

        assertEquals(2.0, result.x(), EPSILON);
        assertEquals(5.0, result.y(), EPSILON);
    }

    @Test
    @DisplayName("Каждая нелинейная трансформация даёт посчитанный вручную результат")
    void everyVariationMatchesExpectedPoint() {
        Point linear = Variation.LINEAR.apply(new Point(3, 4));
        assertEquals(3.0, linear.x(), EPSILON);
        assertEquals(4.0, linear.y(), EPSILON);

        Point sinusoidal = Variation.SINUSOIDAL.apply(new Point(Math.PI / 2, Math.PI / 6));
        assertEquals(1.0, sinusoidal.x(), EPSILON);
        assertEquals(0.5, sinusoidal.y(), EPSILON);

        Point spherical = Variation.SPHERICAL.apply(new Point(3, 4));
        assertEquals(0.12, spherical.x(), EPSILON);
        assertEquals(0.16, spherical.y(), EPSILON);

        Point swirl = Variation.SWIRL.apply(new Point(1, 0));
        assertEquals(Math.sin(1), swirl.x(), EPSILON);
        assertEquals(Math.cos(1), swirl.y(), EPSILON);

        Point horseshoe = Variation.HORSESHOE.apply(new Point(3, 4));
        assertEquals(-1.4, horseshoe.x(), EPSILON);
        assertEquals(4.8, horseshoe.y(), EPSILON);

        Point polar = Variation.POLAR.apply(new Point(1, 0));
        assertEquals(0.5, polar.x(), EPSILON);
        assertEquals(0.0, polar.y(), EPSILON);

        Point heart = Variation.HEART.apply(new Point(1, 0));
        assertEquals(1.0, heart.x(), EPSILON);
        assertEquals(0.0, heart.y(), EPSILON);

        Point disk = Variation.DISK.apply(new Point(1, 0));
        assertEquals(0.0, disk.x(), EPSILON);
        assertEquals(-0.5, disk.y(), EPSILON);
    }

    @Test
    @DisplayName("PNG создаётся, не пуст и совпадает по размеру с конфигом")
    void pngIsCreatedWithConfiguredSize() throws IOException {
        RenderConfig config = createConfig(123, 80, 100_000, 5);

        FractalRenderer renderer = new FractalRenderer();
        BufferedImage rendered = renderer.render(config);

        Path output = tempDir.resolve("test.png");
        renderer.save(rendered, output);

        assertTrue(output.toFile().exists());

        BufferedImage image = ImageIO.read(output.toFile());

        assertNotNull(image);
        assertEquals(config.width(), image.getWidth());
        assertEquals(config.height(), image.getHeight());

        boolean hasNonBlackPixel = false;

        for (int y = 0; y < image.getHeight() && !hasNonBlackPixel; y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0xFFFFFF) != 0) {
                    hasNonBlackPixel = true;
                    break;
                }
            }
        }

        assertTrue(hasNonBlackPixel, "Изображение не должно быть полностью чёрным");
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и число потоков дают одинаковый результат")
    void sameInputsProduceSameImage() {
        RenderConfig firstConfig = createConfig(100, 100, 100_000, 42);
        RenderConfig secondConfig = createConfig(100, 100, 100_000, 42);

        FractalRenderer renderer = new FractalRenderer();

        BufferedImage firstImage = renderer.render(firstConfig);
        BufferedImage secondImage = renderer.render(secondConfig);

        assertTrue(Arrays.equals(getPixels(firstImage), getPixels(secondImage)));
    }

    @Test
    @DisplayName("Разный seed даёт разный результат")
    void differentSeedProducesDifferentImage() {
        RenderConfig firstConfig = createConfig(100, 100, 100_000, 42);
        RenderConfig secondConfig = createConfig(100, 100, 100_000, 123);

        FractalRenderer renderer = new FractalRenderer();

        BufferedImage firstImage = renderer.render(firstConfig);
        BufferedImage secondImage = renderer.render(secondConfig);

        assertFalse(Arrays.equals(getPixels(firstImage), getPixels(secondImage)));
    }

    @Test
    @DisplayName("Внешний SplittableRandom управляет последовательностью рендеринга")
    void externalRandomGeneratorProducesDeterministicImage() {
        RenderConfig config = createConfig(100, 100, 100_000, 42);

        FractalRenderer renderer = new FractalRenderer();

        BufferedImage firstImage = renderer.render(config, new SplittableRandom(123));
        BufferedImage secondImage = renderer.render(config, new SplittableRandom(123));

        assertTrue(Arrays.equals(getPixels(firstImage), getPixels(secondImage)));
    }

    @Test
    @DisplayName("Выбрасывает исключение при ошибке записи PNG")
    void throwsExceptionWhenSavingFails() throws IOException {
        FractalRenderer renderer = new FractalRenderer();
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        Path blockingFile = tempDir.resolve("blocking-file");
        Files.writeString(blockingFile, "this is a file, not a directory");

        Path output = blockingFile.resolve("image.png");

        assertThrows(IllegalStateException.class, () -> renderer.save(image, output));
    }

    private RenderConfig createConfig(int width, int height, long iterations, long seed) {
        return new RenderConfig(
                width,
                height,
                iterations,
                seed,
                tempDir.resolve("result.png"),
                RenderFixtures.sierpinskiAffines(),
                RenderFixtures.defaultVariations(),
                Palette.WARM,
                1);
    }

    private int[] getPixels(BufferedImage image) {
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }
}
