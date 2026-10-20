package academy.cashbackmerge.simulation;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

import academy.cashbackmerge.config.CampaignConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;

/** Итоги, что получили игроки и укладывается ли кампания в бизнес-ограничение */
public record SimulationReport(CampaignConfig config, Strategy strategy, long seed, List<PlayerResult> results) {

    private static final int SHARE_SCALE = 4;

    /** Укладывается ли доля игроков с максимальной наградой в допустимую */
    public enum Status {
        OK,
        FAILED
    }

    public SimulationReport {
        Objects.requireNonNull(config, "Отчёт не собрать без конфига кампании");
        Objects.requireNonNull(strategy, "Отчёт не собрать без стратегии игрока");
        Objects.requireNonNull(results, "Отчёт не собрать без итогов партий");

        if (results.isEmpty()) {
            throw new IllegalArgumentException("Отчёт не собрать: нет ни одной партии");
        }
        results = List.copyOf(results);
    }

    /** Сколько партий сыграно */
    public int players() {
        return results.size();
    }

    /** Сколько игроков закончили партию с каждой максимальной плиткой, по возрастанию плитки */
    public SortedMap<Integer, Long> maxTileCounts() {
        return results.stream().collect(groupingBy(PlayerResult::maxTile, TreeMap::new, counting()));
    }

    /** Сколько игроков получили каждую награду, по возрастанию награды */
    public SortedMap<Long, Long> rewardCounts() {
        return results.stream().collect(groupingBy(PlayerResult::reward, TreeMap::new, counting()));
    }

    /** Средний score, округлённый до сотых */
    public BigDecimal averageScore() {
        long total = results.stream().mapToLong(PlayerResult::score).sum();
        return BigDecimal.valueOf(total).divide(BigDecimal.valueOf(players()), 2, RoundingMode.HALF_UP);
    }

    /** Самый большой score среди всех партий */
    public long maxScore() {
        return results.stream().mapToLong(PlayerResult::score).max().orElseThrow();
    }

    /** Сколько игроков получили максимальную награду, то есть дошли до плитки maxRewardCashback или выше */
    public long maxRewardPlayers() {
        return results.stream()
                .filter(result -> result.maxTile() >= config.maxRewardCashback())
                .count();
    }

    /** Доля count от всех игроков, округлённая до четырёх знаков */
    public BigDecimal share(long count) {
        return BigDecimal.valueOf(count).divide(BigDecimal.valueOf(players()), SHARE_SCALE, RoundingMode.HALF_UP);
    }

    /** Доля игроков с максимальной наградой, округлённая для показа */
    public BigDecimal maxRewardRate() {
        return share(maxRewardPlayers());
    }

    /** OK, если доля игроков с максимальной наградой не больше допустимой */
    public Status status() {
        BigDecimal allowedPlayers = config.maxRewardAllowedRate().multiply(BigDecimal.valueOf(players()));
        return BigDecimal.valueOf(maxRewardPlayers()).compareTo(allowedPlayers) <= 0 ? Status.OK : Status.FAILED;
    }
}
