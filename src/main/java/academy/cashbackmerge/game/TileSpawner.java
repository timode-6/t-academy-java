package academy.cashbackmerge.game;

import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Взвешенный выбор новой плитки */
public final class TileSpawner {

    /**
     * Отрезок числовой прямой, закрепленный за одним номиналом, то есть бросок попадает в этот номинал, если он меньше
     * {@code upperBound} и не попал ни в один предыдущий отрезок
     */
    private record Bucket(int cashback, int upperBound) {}

    private final List<Bucket> buckets;
    private final int totalWeight;

    public TileSpawner(List<SpawnRule> rules) {
        Objects.requireNonNull(rules, "Генератор плиток не получится создать без spawn-правил");
        if (rules.isEmpty()) {
            throw new IllegalArgumentException("Список spawn-правил пуст");
        }
        BigDecimal multiplier = BigDecimal.TEN.pow(maxScale(rules));
        List<Bucket> accumulated = new ArrayList<>(rules.size());
        int upperBound = 0;
        for (SpawnRule rule : rules) {
            // если переполнится, будет выброшено исключение, а не отрицательная граница int
            upperBound = Math.addExact(
                    upperBound, rule.probability().multiply(multiplier).intValueExact());
            accumulated.add(new Bucket(rule.cashback(), upperBound));
        }
        this.buckets = List.copyOf(accumulated);
        this.totalWeight = upperBound;
    }

    /** Наибольшее количество значащих после запятой */
    private static int maxScale(List<SpawnRule> rules) {
        int scale = 0;
        for (SpawnRule rule : rules) {
            scale = Math.max(scale, rule.probability().stripTrailingZeros().scale());
        }
        return scale;
    }

    /** Номинал очередной плитки, выбранный по весам из конфига */
    public int nextCashback(Random random) {
        Objects.requireNonNull(random, "Чтобы совершить бросок, нужен генератор случайных чисел");
        int roll = random.nextInt(totalWeight);
        for (Bucket bucket : buckets) {
            if (roll < bucket.upperBound()) {
                return bucket.cashback();
            }
        }
        throw new IllegalStateException("Бросок " + roll + " вышел за суммарный вес " + totalWeight);
    }

    /** Ставит ровно одну новую плитку в случайную пустую клетку */
    public Board spawnInto(Board board, Random random) {
        Objects.requireNonNull(board, "Некуда ставить плитку, так как не передано поле");
        Objects.requireNonNull(random, "Для появления плитки нужен генератор случайных чисел");
        List<Cell> free = board.emptyCells();
        if (free.isEmpty()) {
            throw new IllegalStateException("На поле нет пустых клеток: ставить плитку некуда");
        }
        Cell cell = free.get(random.nextInt(free.size()));
        return board.withTile(cell.row(), cell.col(), nextCashback(random));
    }
}
