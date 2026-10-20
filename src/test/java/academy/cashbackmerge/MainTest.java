package academy.cashbackmerge;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Пункт чек-листа MR1: ошибка в конфиге видна человеку понятным сообщением, а не стектрейсом */
@DisplayName("Командная строка")
class MainTest {

    @Test
    @DisplayName("Ошибка в конфиге: одна строка в stderr, без стектрейса, код возврата 2")
    void configErrorIsOneLine(@TempDir Path directory) throws IOException {
        Path config = directory.resolve("broken.json");
        String example = Files.readString(Path.of("config", "campaign.example.json"));
        Files.writeString(config, example.replace("\"movesLimit\": 100", "\"movesLimit\": 0"));

        CliRunner.Result result = CliRunner.run("--config", config.toString());

        assertThat(result.exitCode()).as("%s", result).isEqualTo(Main.EXIT_FAILURE);
        assertThat(result.stderr()).as("%s", result).contains("movesLimit").doesNotContain("Exception");
        assertThat(result.stdout()).as("при ошибке поле не печатается").isEmpty();
    }

    @Test
    @DisplayName("simulate пишет отчёт в --output и печатает статус")
    void simulateWritesReport(@TempDir Path directory) throws IOException {
        Path report = directory.resolve("report.md");

        CliRunner.Result result =
                CliRunner.run("simulate", "--players", "50", "--seed", "42", "--output", report.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout()).as("%s", result).contains("статус");
        assertThat(Files.readString(report))
                .contains("# Отчёт симуляции", "| Игроков | 50 |", "| Seed | 42 |")
                .contains("| Стратегия | random |", "| Статус |");
    }

    @Test
    @DisplayName("simulate без --output печатает отчёт в консоль")
    void simulatePrintsReportWithoutOutput() {
        CliRunner.Result result = CliRunner.run("simulate", "--players", "20", "--seed", "7");

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout()).as("%s", result).contains("| Игроков | 20 |", "| Seed | 7 |");
    }

    @Test
    @DisplayName("Понятная ошибка и код возврата 2, если неизвестная стратегия")
    void unknownStrategyIsRejected() {
        CliRunner.Result result = CliRunner.run("simulate", "--strategy", "smart");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(Main.EXIT_FAILURE);
        assertThat(result.stderr()).as("%s", result).contains("smart").doesNotContain("Exception");
    }

    @Test
    @DisplayName("simulate с --output в файл .html пишет HTML-отчёт")
    void simulateWritesHtmlReport(@TempDir Path directory) throws IOException {
        Path report = directory.resolve("report.html");

        CliRunner.Result result =
                CliRunner.run("simulate", "--players", "50", "--seed", "42", "--output", report.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(Files.readString(report))
                .startsWith("<!DOCTYPE html>")
                .contains("<tr><td>Игроков</td><td>50</td></tr>");
    }
}
