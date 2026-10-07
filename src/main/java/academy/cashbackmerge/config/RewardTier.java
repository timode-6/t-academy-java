package academy.cashbackmerge.config;

/** Награда за партию, в которой максимальная собранная плитка равна {@code cashback} */
public record RewardTier(int cashback, long reward) {

    public RewardTier {
        if (cashback <= 0) {
            throw new IllegalArgumentException("Номинал плитки должен быть положительным, получено " + cashback);
        }
        if (reward < 0) {
            throw new IllegalArgumentException("Награда не может быть отрицательной, получено " + reward);
        }
    }
}
