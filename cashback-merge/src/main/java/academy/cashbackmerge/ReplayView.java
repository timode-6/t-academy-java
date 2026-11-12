package academy.cashbackmerge;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.game.GameState;
import academy.cashbackmerge.game.Replay;
import java.util.List;
import java.util.Locale;

/** Replay в консоли. Тут начальное поле, поле после каждого хода и итог партии */
final class ReplayView {

    private ReplayView() {}

    static String render(Replay replay, CampaignConfig config) {
        StringBuilder text = new StringBuilder("\nНачальное поле\n");
        text.append(BoardView.render(replay.start().board())).append('\n');

        List<Replay.Step> steps = replay.steps();
        for (int i = 0; i < steps.size(); i++) {
            text.append(step(i + 1, steps.get(i)));
        }

        GameState end = replay.end();
        int maxTile = end.board().maxTile();
        text.append("\nИтог: ходов сделано ")
                .append(end.movesUsed())
                .append(" из ")
                .append(end.movesLimit());
        text.append(", максимальная плитка ").append(maxTile).append("%, счёт ").append(end.score());
        text.append(", награда ").append(config.rewardFor(maxTile)).append('\n');
        return text.toString();
    }

    /** Gоле после него одного хода или пометка, что ход не засчитан */
    private static String step(int number, Replay.Step step) {
        String move = "\nХод " + number + ": " + step.direction().name().toLowerCase(Locale.ROOT);
        if (!step.result().valid()) {
            return move + " - ничего не сдвинулось, ход не засчитан\n";
        }
        GameState state = step.result().state();
        return move + "\n" + BoardView.render(state.board()) + "\nСчёт " + state.score() + "\n";
    }
}
