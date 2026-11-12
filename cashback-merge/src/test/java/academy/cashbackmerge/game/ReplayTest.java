package academy.cashbackmerge.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Бонус: replay партии по seed и списку ходов */
@DisplayName("Replay партии")
class ReplayTest {

    private static final long SEED = 42L;

    private static final List<Direction> MOVES =
            List.of(Direction.UP, Direction.LEFT, Direction.DOWN, Direction.RIGHT, Direction.UP, Direction.LEFT);

    private static Game game(int movesLimit) {
        return new Game(new CampaignConfig(
                4,
                movesLimit,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                List.of(new RewardTier(2, 0), new RewardTier(32, 2000)),
                32,
                new BigDecimal("0.20")));
    }

    @Test
    @DisplayName("Replay начинается с того же поля, что и новая партия с этим seed")
    void startsFromSeededBoard() {
        Game game = game(100);

        assertThat(Replay.of(game, SEED, MOVES).start()).isEqualTo(game.newGame(new Random(SEED)));
    }

    @Test
    @DisplayName("Replay - та же партия, что сыграна через Game с одним Random(seed)")
    void replayMatchesGamePlayedWithOneRandom() {
        Game game = game(100);
        Random random = new Random(SEED);
        GameState state = game.newGame(random);
        for (Direction move : MOVES) {
            state = game.applyMove(state, move, random).state();
        }

        assertThat(Replay.of(game, SEED, MOVES).end()).isEqualTo(state);
    }

    @Test
    @DisplayName("Невалидный ход попадает в replay, но не тратит ни ход, ни случайность")
    void invalidMoveIsRecordedButChangesNothing() {
        Game game = game(100);

        // на стартовом поле seed 42 обе плитки стоят у правого края, поэтому right ничего не сдвигает
        Replay withInvalid = Replay.of(game, SEED, List.of(Direction.RIGHT, Direction.UP, Direction.LEFT));
        Replay withoutInvalid = Replay.of(game, SEED, List.of(Direction.UP, Direction.LEFT));

        assertThat(withInvalid.steps()).hasSize(3);
        assertThat(withInvalid.steps().getFirst().result().valid()).isFalse();
        assertThat(withInvalid.end()).isEqualTo(withoutInvalid.end());
    }

    @Test
    @DisplayName("Понятная ошибка, а не обрезанная партия, если ходов в списке больше, чем позволяет лимит ")
    void movesBeyondLimitAreRejected() {
        Game shortGame = game(2);
        List<Direction> moves = List.of(Direction.UP, Direction.LEFT, Direction.DOWN);

        assertThatThrownBy(() -> Replay.of(shortGame, SEED, moves))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("лимит 2");
    }
}
