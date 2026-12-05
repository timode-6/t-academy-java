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
}
