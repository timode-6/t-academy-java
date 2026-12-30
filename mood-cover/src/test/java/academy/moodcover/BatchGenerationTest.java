package academy.moodcover;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BatchGenerationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Пакетная генерация совпадает с отдельными рендерами")
    void batchMatchesStandaloneRenders() throws IOException {
        var batch = CliRunner.run(
                tempDir,
                null,
                "--width",
                "120",
                "--height",
                "120",
                "--iterations",
                "20001",
                "--threads",
                "2",
                "--gamma",
                "2.2",
                "--symmetry-level",
                "4",
                "--seed",
                "41",
                "--batch",
                "3",
                "--output",
                "cover.v2.png");

        assertThat(batch.exitCode()).as(batch.toString()).isZero();

        try (var files = Files.list(tempDir)) {
            assertThat(files.map(path -> path.getFileName().toString()))
                    .containsExactlyInAnyOrder("cover.v2-1.png", "cover.v2-2.png", "cover.v2-3.png");
        }

        for (int i = 0; i < 3; i++) {
            var standalone = CliRunner.run(
                    tempDir,
                    null,
                    "--width",
                    "120",
                    "--height",
                    "120",
                    "--iterations",
                    "20001",
                    "--threads",
                    "2",
                    "--gamma",
                    "2.2",
                    "--symmetry-level",
                    "4",
                    "--seed",
                    Long.toString(41L + i),
                    "--output",
                    "standalone.png");

            assertThat(standalone.exitCode()).as(standalone.toString()).isZero();

            assertSamePixels(tempDir.resolve("cover.v2-" + (i + 1) + ".png"), tempDir.resolve("standalone.png"));
        }
    }

    @Test
    @DisplayName("Batch 1 сохраняет поведение обычной генерации")
    void singleImageCompatibility() throws IOException {
        var explicit = CliRunner.run(
                tempDir,
                null,
                "--width",
                "120",
                "--height",
                "120",
                "--iterations",
                "20001",
                "--seed",
                Long.toString(Long.MAX_VALUE),
                "--batch",
                "1",
                "--output",
                "explicit.png");

        var implicit = CliRunner.run(
                tempDir,
                null,
                "--width",
                "120",
                "--height",
                "120",
                "--iterations",
                "20001",
                "--seed",
                Long.toString(Long.MAX_VALUE),
                "--output",
                "implicit.png");

        assertThat(explicit.exitCode()).as(explicit.toString()).isZero();
        assertThat(implicit.exitCode()).as(implicit.toString()).isZero();

        try (var files = Files.list(tempDir)) {
            assertThat(files.map(path -> path.getFileName().toString()))
                    .containsExactlyInAnyOrder("explicit.png", "implicit.png");
        }

        assertSamePixels(tempDir.resolve("explicit.png"), tempDir.resolve("implicit.png"));
    }

    @ParameterizedTest
    @CsvSource({"0, 5", "-1, 5", "2, 9223372036854775807"})
    @DisplayName("Некорректная пакетная генерация не создаёт файлов")
    void invalidBatchWritesNothing(int batch, long seed) throws IOException {
        var result = CliRunner.run(
                tempDir,
                null,
                "--width",
                "120",
                "--height",
                "120",
                "--iterations",
                "20001",
                "--batch",
                Integer.toString(batch),
                "--seed",
                Long.toString(seed),
                "--output",
                "cover.png");

        assertThat(result.exitCode()).as(result.toString()).isNotZero();

        try (var files = Files.list(tempDir)) {
            assertThat(files).isEmpty();
        }
    }

    private static void assertSamePixels(Path expected, Path actual) throws IOException {
        var expectedImage = ImageIO.read(expected.toFile());
        var actualImage = ImageIO.read(actual.toFile());

        assertThat(expectedImage).isNotNull();
        assertThat(actualImage).isNotNull();

        int width = expectedImage.getWidth();
        int height = expectedImage.getHeight();

        assertThat(actualImage.getWidth()).isEqualTo(width);
        assertThat(actualImage.getHeight()).isEqualTo(height);

        assertThat(actualImage.getRGB(0, 0, width, height, null, 0, width))
                .isEqualTo(expectedImage.getRGB(0, 0, width, height, null, 0, width));
    }
}
