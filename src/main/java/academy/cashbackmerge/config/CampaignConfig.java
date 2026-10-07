package academy.cashbackmerge.config;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Конфигурация кампании */
public record CampaignConfig(
        int boardSize,
        int movesLimit,
        List<SpawnRule> spawnRules,
        List<RewardTier> rewardTable,
        int maxRewardCashback,
        BigDecimal maxRewardAllowedRate) {

    public CampaignConfig {
        Objects.requireNonNull(spawnRules, "spawnRules");
        Objects.requireNonNull(rewardTable, "rewardTable");
        Objects.requireNonNull(maxRewardAllowedRate, "maxRewardAllowedRate");

        if (boardSize <= 0) {
            throw new IllegalArgumentException("Размер поля должен быть положительным, получено " + boardSize);
        }
        if (movesLimit <= 0) {
            throw new IllegalArgumentException("movesLimit должен быть положительным, получено " + movesLimit);
        }
        if (spawnRules.isEmpty()) {
            throw new IllegalArgumentException("Список spawn-правил пуст: плиткам неоткуда появляться");
        }
        if (rewardTable.isEmpty()) {
            throw new IllegalArgumentException("Таблица наград пуста");
        }

        requireDistinctSpawnCashbacks(spawnRules);
        requireProbabilitiesSumToOne(spawnRules);
        requireDistinctRewardCashbacks(rewardTable);
        requireRate(maxRewardAllowedRate);
        requireTierExists(rewardTable, maxRewardCashback);

        spawnRules = List.copyOf(spawnRules);
        rewardTable = List.copyOf(rewardTable);
    }

    private static void requireDistinctSpawnCashbacks(List<SpawnRule> rules) {
        Set<Integer> seen = new HashSet<>();
        for (SpawnRule rule : rules) {
            if (!seen.add(rule.cashback())) {
                throw new IllegalArgumentException(
                        "Плитка " + rule.cashback() + "% встречается в spawn-правилах дважды");
            }
        }
    }

    /**
     * Сравнение через {@code compareTo}, а не {@code equals}: у {@link BigDecimal} равенство учитывает масштаб, и
     * {@code new BigDecimal("1.00").equals(BigDecimal.ONE)} равно {@code false}.
     */
    private static void requireProbabilitiesSumToOne(List<SpawnRule> rules) {
        BigDecimal sum = BigDecimal.ZERO;
        for (SpawnRule rule : rules) {
            sum = sum.add(rule.probability());
        }
        if (sum.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException("Сумма вероятностей spawn-правил должна быть равна 1, получено " + sum);
        }
    }

    private static void requireDistinctRewardCashbacks(List<RewardTier> tiers) {
        Set<Integer> seen = new HashSet<>();
        for (RewardTier tier : tiers) {
            if (!seen.add(tier.cashback())) {
                throw new IllegalArgumentException(
                        "Плитка " + tier.cashback() + "% встречается в таблице наград дважды");
            }
        }
    }

    private static void requireRate(BigDecimal rate) {
        if (rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("maxRewardAllowedRate должен быть в диапазоне [0, 1], получено " + rate);
        }
    }

    private static void requireTierExists(List<RewardTier> tiers, int cashback) {
        for (RewardTier tier : tiers) {
            if (tier.cashback() == cashback) {
                return;
            }
        }
        throw new IllegalArgumentException(
                "В таблице наград нет плитки " + cashback + "%, указанной в maxRewardCashback");
    }
}
