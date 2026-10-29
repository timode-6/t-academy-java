package academy.cashbackmerge.simulation;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.game.Game;
import academy.cashbackmerge.game.GameState;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Батч-симуляция, то есть много партий по одному конфигу и одной стратегии */
public final class Simulation {

    private Simulation() {}

    /** Играет players партий подряд */
    public static List<PlayerResult> run(CampaignConfig config, Strategy strategy, int players, long seed) {
        Objects.requireNonNull(config, "Симуляцию не запустить без конфига кампании");
        Objects.requireNonNull(strategy, "Симуляцию не запустить без стратегии игрока");

        if (players <= 0) {
            throw new IllegalArgumentException("Число игроков должно быть положительным, получено " + players);
        }

        Game game = new Game(config);
        Random random = new Random(seed);
        List<PlayerResult> results = new ArrayList<>(players);
        for (int player = 0; player < players; player++) {
            GameState end = strategy.play(game, game.newGame(random), random);
            int maxTile = end.board().maxTile();
            results.add(new PlayerResult(maxTile, config.rewardFor(maxTile), end.score()));
        }
        return List.copyOf(results);
    }
}
