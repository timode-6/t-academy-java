package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FractalRendererTest {

    private static final int WIDTH = 10;
    private static final int HEIGHT = 5;
    private static final int BLACK = 0x000000;

    @Test
    @DisplayName("Создаёт чёрное изображение для пустой гистограммы")
    void createsBlackImageForEmptyHistogram() {
        FractalRenderer renderer = new FractalRenderer();
        Histogram histogram = new Histogram(WIDTH * HEIGHT);

        BufferedImage image = renderer.createImage(WIDTH, HEIGHT, histogram);

        assertNotNull(image);
        assertEquals(WIDTH, image.getWidth());
        assertEquals(HEIGHT, image.getHeight());

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                assertEquals(BLACK, image.getRGB(x, y) & 0xFFFFFF);
            }
        }
    }

    @Test
    @DisplayName("Равномерно распределяет итерации между потоками")
    void distributesIterationsEvenly() {
        assertEquals(2L, FractalRenderer.iterationsForWorker(8L, 4, 0));
        assertEquals(2L, FractalRenderer.iterationsForWorker(8L, 4, 1));
        assertEquals(2L, FractalRenderer.iterationsForWorker(8L, 4, 2));
        assertEquals(2L, FractalRenderer.iterationsForWorker(8L, 4, 3));
    }

    @Test
    @DisplayName("Распределяет остаток итераций без потерь")
    void distributesRemainingIterations() {
        assertEquals(3L, FractalRenderer.iterationsForWorker(10L, 4, 0));
        assertEquals(3L, FractalRenderer.iterationsForWorker(10L, 4, 1));
        assertEquals(2L, FractalRenderer.iterationsForWorker(10L, 4, 2));
        assertEquals(2L, FractalRenderer.iterationsForWorker(10L, 4, 3));
    }

    @Test
    @DisplayName("Гамма 2 преобразует яркость 0.25 в 0.5")
    void appliesGammaCorrection() {
        assertEquals(0.5, FractalRenderer.applyGamma(0.25, 2.0), 1e-12);
    }

    @Test
    @DisplayName("Единичная гамма не изменяет яркость")
    void preservesBrightnessWithDefaultGamma() {
        assertEquals(0.25, FractalRenderer.applyGamma(0.25, 1.0));
    }

    @Test
    @DisplayName("Гамма-коррекция сохраняет крайние значения яркости")
    void preservesBrightnessBoundaries() {
        assertEquals(0.0, FractalRenderer.applyGamma(0.0, 2.2));
        assertEquals(1.0, FractalRenderer.applyGamma(1.0, 2.2));
    }

    @Test
    @DisplayName("Гамма-коррекция увеличивает яркость пикселя")
    void gammaCorrectionBrightensPixel() {
        Histogram histogram = new Histogram(2);

        histogram.add(0, 0xFFFFFF);

        for (int i = 0; i < 15; i++) {
            histogram.add(1, 0xFFFFFF);
        }

        FractalRenderer renderer = new FractalRenderer();

        BufferedImage original = renderer.createImage(2, 1, histogram);
        BufferedImage corrected = renderer.createImage(2, 1, histogram, 2.0);

        assertEquals(0x404040, original.getRGB(0, 0) & 0xFFFFFF);
        assertEquals(0x808080, corrected.getRGB(0, 0) & 0xFFFFFF);
        assertEquals(original.getRGB(1, 0), corrected.getRGB(1, 0));
    }
}
