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

    @Test
    @DisplayName("replay печатает каждый ход и итог, невалидный ход помечает")
    void replayPrintsEveryMove() {
        // на стартовом поле seed 42 обе плитки стоят у правого края, поэтому right ничего не сдвигает
        CliRunner.Result result = CliRunner.run("replay", "--seed", "42", "--moves", "right,up,left");

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout())
                .as("%s", result)
                .contains("Начальное поле", "Ход 1: right - ничего не сдвинулось, ход не засчитан")
                .contains("Ход 2: up", "Ход 3: left", "Итог: ходов сделано 2 из 100");
    }

    @Test
    @DisplayName("replay начинается с того же поля, что показывает запуск с тем же seed")
    void replayStartsFromBoardShownByRun() {
        String run = CliRunner.run("--seed", "42").stdout();
        String replay = CliRunner.run("replay", "--seed", "42", "--moves", "up").stdout();

        String startBoard = run.substring(run.indexOf('+')).strip();
        assertThat(replay).contains(startBoard);
    }

    @Test
    @DisplayName("replay без --seed или с неизвестным ходом: понятная ошибка и код возврата 2")
    void replayRejectsBadInput() {
        CliRunner.Result noSeed = CliRunner.run("replay", "--moves", "left");
        CliRunner.Result badMove = CliRunner.run("replay", "--seed", "42", "--moves", "left,jump");

        assertThat(noSeed.exitCode()).as("%s", noSeed).isEqualTo(Main.EXIT_FAILURE);
        assertThat(noSeed.stderr()).as("%s", noSeed).contains("--seed");
        assertThat(badMove.exitCode()).as("%s", badMove).isEqualTo(Main.EXIT_FAILURE);
        assertThat(badMove.stderr()).as("%s", badMove).contains("jump");
    }
}
