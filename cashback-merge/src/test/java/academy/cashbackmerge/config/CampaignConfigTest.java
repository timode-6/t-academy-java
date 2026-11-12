package academy.cashbackmerge.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Инварианты конфига, которые не покрывают обязательные тесты */
@DisplayName("Инварианты конфига кампании")
class CampaignConfigTest {

    private static final List<SpawnRule> SPAWN_RULES =
            List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15")));

    private static final List<RewardTier> REWARDS = List.of(new RewardTier(2, 0), new RewardTier(32, 2000));

    private static CampaignConfig config(int boardSize) {
        return new CampaignConfig(boardSize, 100, SPAWN_RULES, REWARDS, 32, new BigDecimal("0.20"));
    }

    private static CampaignConfig configWithRate(String rate) {
        return new CampaignConfig(4, 100, SPAWN_RULES, REWARDS, 32, new BigDecimal(rate));
    }

    private static CampaignConfig configWithTable(List<RewardTier> table) {
        return new CampaignConfig(4, 100, SPAWN_RULES, table, 32, new BigDecimal("0.20"));
    }

    private static final List<RewardTier> FULL_TABLE = List.of(
            new RewardTier(2, 0),
            new RewardTier(4, 50),
            new RewardTier(8, 150),
            new RewardTier(16, 500),
            new RewardTier(32, 2000));

    @ParameterizedTest
    @ValueSource(ints = {0, 1, -1})
    @DisplayName("Поле меньше 2x2 отклоняется: на нём плитки не смогут слиться")
    void boardTooSmallToMergeIsRejected(int boardSize) {
        assertThatThrownBy(() -> config(boardSize))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Размер поля");
    }

    @ParameterizedTest
    @ValueSource(ints = {17, 44, 46_341, 65_536})
    @DisplayName("Поле больше 16x16 отклоняется: и лишняя цифра, и размер, на котором size * size переполняет int")
    void boardTooLargeIsRejected(int boardSize) {
        assertThatThrownBy(() -> config(boardSize))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("не больше " + CampaignConfig.MAX_BOARD_SIZE);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4, 5, 16})
    @DisplayName("Поле от 2x2 до 16x16 принимается")
    void boardWithinLimitsIsAccepted(int boardSize) {
        assertThatCode(() -> config(boardSize)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Вероятность точнее 9 знаков после запятой отклоняется: веса не поместятся в int")
    void tooPreciseProbabilityIsRejected() {
        assertThatThrownBy(() -> new SpawnRule(1, new BigDecimal("0.1234567891")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("10 знаков");
    }

    @Test
    @DisplayName("Хвостовые нули точность не добавляют: 0.8500000000 принимается")
    void trailingZerosAreNotPrecision() {
        assertThatCode(() -> new SpawnRule(1, new BigDecimal("0.8500000000"))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Повторяющийся номинал в spawn-правилах отклоняется")
    void duplicateSpawnCashbackIsRejected() {
        assertThatThrownBy(() -> new CampaignConfig(
                        4,
                        100,
                        List.of(new SpawnRule(1, new BigDecimal("0.5")), new SpawnRule(1, new BigDecimal("0.5"))),
                        List.of(new RewardTier(2, 0), new RewardTier(32, 2000)),
                        32,
                        new BigDecimal("0.20")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("дважды");
    }

    @Test
    @DisplayName("Повторяющийся номинал в таблице наград отклоняется")
    void duplicateRewardCashbackIsRejected() {
        assertThatThrownBy(() -> new CampaignConfig(
                        4,
                        100,
                        SPAWN_RULES,
                        List.of(new RewardTier(32, 100), new RewardTier(32, 2000)),
                        32,
                        new BigDecimal("0.20")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("дважды");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "1.01"})
    @DisplayName("Доля игроков с максимальной наградой вне [0, 1] отклоняется")
    void rateOutsideZeroToOneIsRejected(String rate) {
        assertThatThrownBy(() -> configWithRate(rate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maxRewardAllowedRate");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "1", "1.00"})
    @DisplayName("Границы 0 и 1 включены, и масштаб не мешает: 1.00 - это та же единица")
    void rateBoundsAreAccepted(String rate) {
        assertThatCode(() -> configWithRate(rate)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("maxRewardCashback, которого нет в таблице наград, отклоняется")
    void maxRewardCashbackMustExistInRewardTable() {
        assertThatThrownBy(() -> new CampaignConfig(
                        4,
                        100,
                        List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                        List.of(new RewardTier(2, 0), new RewardTier(4, 50)),
                        32,
                        new BigDecimal("0.20")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32");
    }

    @ParameterizedTest(name = "максимальная плитка {0}% -> награда {1}")
    @CsvSource({"16, 500", "32, 2000", "64, 2000", "1, 0"})
    @DisplayName("Награда берётся по старшему tier, до которого дошла максимальная плитка")
    void rewardComesFromHighestReachedTier(int maxTile, long reward) {
        assertThat(configWithTable(FULL_TABLE).rewardFor(maxTile)).isEqualTo(reward);
    }

    @Test
    @DisplayName("Порядок tier в конфиге не важен")
    void tierOrderDoesNotMatter() {
        assertThat(configWithTable(FULL_TABLE.reversed()).rewardFor(16)).isEqualTo(500);
    }
}
