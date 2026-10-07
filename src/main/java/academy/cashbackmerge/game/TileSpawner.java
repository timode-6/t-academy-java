package academy.cashbackmerge.game;

import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Взвешенный выбор новой плитки */
public final class TileSpawner {

    private final int[] cashbacks;
    private final int[] cumulativeWeights;
    private final int totalWeight;

    public TileSpawner(List<SpawnRule> rules) {
        Objects.requireNonNull(rules, "rules");
        if (rules.isEmpty()) {
            throw new IllegalArgumentException("Список spawn-правил пуст");
        }
        BigDecimal multiplier = BigDecimal.TEN.pow(maxScale(rules));
        this.cashbacks = new int[rules.size()];
        this.cumulativeWeights = new int[rules.size()];
        int running = 0;
        for (int i = 0; i < rules.size(); i++) {
            SpawnRule rule = rules.get(i);
            running += rule.probability().multiply(multiplier).intValueExact();
            cashbacks[i] = rule.cashback();
            cumulativeWeights[i] = running;
        }
        this.totalWeight = running;
    }

    private static int maxScale(List<SpawnRule> rules) {
        int scale = 0;
        for (SpawnRule rule : rules) {
            scale = Math.max(scale, rule.probability().scale());
        }
        return scale;
    }

    /** Номинал очередной плитки, выбранный по весам из конфига */
    public int nextCashback(Random random) {
        Objects.requireNonNull(random, "random");
        int roll = random.nextInt(totalWeight);
        for (int i = 0; i < cumulativeWeights.length; i++) {
            if (roll < cumulativeWeights[i]) {
                return cashbacks[i];
            }
        }
        throw new IllegalStateException("Бросок " + roll + " вышел за суммарный вес " + totalWeight);
    }

    /** Ставит ровно одну новую плитку в случайную пустую клетку */
    public Board spawnInto(Board board, Random random) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(random, "random");
        List<Cell> free = board.emptyCells();
        if (free.isEmpty()) {
            throw new IllegalStateException("На поле нет пустых клеток: ставить плитку некуда");
        }
        Cell cell = free.get(random.nextInt(free.size()));
        return board.withTile(cell.row(), cell.col(), nextCashback(random));
    }

    /** Суммарный вес - он же знаменатель вероятностей */
    public int totalWeight() {
        return totalWeight;
    }
}
