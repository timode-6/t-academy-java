package academy.moodcover;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.FractalRenderer;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Variation;
import academy.moodcover.render.WeightedVariation;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final int DEFAULT_WIDTH = 1920;
    private static final int DEFAULT_HEIGHT = 1080;
    private static final long DEFAULT_ITERATIONS = 2_500_000;
    private static final long DEFAULT_SEED = 5;

    private static final int SUCCESS_EXIT_CODE = 0;
    private static final int ERROR_EXIT_CODE = 1;

    private static final double HALF = 0.5;
    private static final double QUARTER = 0.25;
    private static final double TRIANGLE_HEIGHT = Math.sqrt(3.0) / 4.0;
    private static final double SINUSOIDAL_WEIGHT = 0.4;

    private Main() {}

    public static void main(String[] args) {
        int exitCode = run(args);

        if (exitCode != SUCCESS_EXIT_CODE) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        try {
            RenderConfig config = new RenderConfig(
                    DEFAULT_WIDTH,
                    DEFAULT_HEIGHT,
                    DEFAULT_ITERATIONS,
                    DEFAULT_SEED,
                    Path.of("result.png"),
                    List.of(
                            new AffineTransform(HALF, 0, 0, 0, HALF, 0),
                            new AffineTransform(HALF, 0, HALF, 0, HALF, 0),
                            new AffineTransform(HALF, 0, QUARTER, 0, HALF, TRIANGLE_HEIGHT)),
                    List.of(
                            new WeightedVariation(Variation.LINEAR, 1.0),
                            new WeightedVariation(Variation.SINUSOIDAL, SINUSOIDAL_WEIGHT)));

            FractalRenderer renderer = new FractalRenderer();
            renderer.save(renderer.render(config), config.output());

            String message = "Изображение успешно сохранено: " + config.output();
            LOG.info(message);
            System.out.println(message);

            return SUCCESS_EXIT_CODE;
        } catch (IllegalStateException | IllegalArgumentException exception) {
            LOG.error("Не удалось создать изображение", exception);
            System.err.println("Ошибка генерации изображения: " + exception.getMessage());

            return ERROR_EXIT_CODE;
        }
    }
}
