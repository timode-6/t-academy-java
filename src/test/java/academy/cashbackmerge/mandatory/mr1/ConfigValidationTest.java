package academy.cashbackmerge.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: конфиг кампании. */
@DisplayName("MR1. Конфиг кампании")
class ConfigValidationTest {

    private static final List<RewardTier> REWARDS =
            List.of(new RewardTier(2, 0), new RewardTier(4, 50), new RewardTier(32, 2000));

    private static final List<SpawnRule> SPAWN_RULES =
            List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15")));

    private static final BigDecimal ALLOWED_RATE = new BigDecimal("0.20");

    private static CampaignConfig config(int movesLimit, List<SpawnRule> spawnRules) {
        return new CampaignConfig(4, movesLimit, spawnRules, REWARDS, 32, ALLOWED_RATE);
    }

    @Test
    @DisplayName("Валидный конфиг принимается")
    void validConfigIsAccepted() {
        assertThatCode(() -> config(100, SPAWN_RULES)).doesNotThrowAnyException();

        CampaignConfig config = config(100, SPAWN_RULES);

        assertThat(config.boardSize()).isEqualTo(4);
        assertThat(config.movesLimit()).isEqualTo(100);
        assertThat(config.spawnRules()).hasSize(2);
        assertThat(config.maxRewardCashback()).isEqualTo(32);
    }

    @Test
    @DisplayName("Сумма вероятностей spawn-правил не равна 1 — конфиг отклоняется")
    void probabilitiesNotSummingToOneAreRejected() {
        List<SpawnRule> belowOne =
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.10")));

        assertThatThrownBy(() -> config(100, belowOne))
                .as("сумма меньше единицы тоже не равна 1")
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("0.95");
    }

    @Test
    @DisplayName("movesLimit <= 0 — конфиг отклоняется")
    void nonPositiveMovesLimitIsRejected() {
        assertThatThrownBy(() -> config(0, SPAWN_RULES))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("movesLimit");

        assertThatThrownBy(() -> config(-1, SPAWN_RULES)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Пустой список spawn-правил — конфиг отклоняется")
    void emptySpawnRulesAreRejected() {
        assertThatThrownBy(() -> config(100, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("spawn");
    }
}
