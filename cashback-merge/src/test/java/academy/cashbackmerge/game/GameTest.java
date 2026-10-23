package academy.cashbackmerge.game;

import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/* Что берётся из конфига и сколько плиток ставится */
@DisplayName("Начало партии")
class GameTest {

    private static final long SEED = 42L;

    private static Game game(int boardSize, int movesLimit) {
        return new Game(new CampaignConfig(
                boardSize,
                movesLimit,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                List.of(new RewardTier(2, 0), new RewardTier(32, 2000)),
                32,
                new BigDecimal("0.20")));
    }

    /* Номиналы всех плиток на поле */
    private static List<Integer> tiles(Board board) {
        List<Integer> tiles = new ArrayList<>();
        for (int row = 0; row < board.size(); row++) {
            for (int col = 0; col < board.size(); col++) {
                if (board.tileAt(row, col) != Board.EMPTY) {
                    tiles.add(board.tileAt(row, col));
                }
            }
        }
        return tiles;
    }

    @Test
    @DisplayName("Новая партия: поле и лимит из конфига, стартовые плитки из spawn-правил, счёт нулевой")
    void newGameFollowsConfig() {
        GameState state = game(5, 30).newGame(new Random(SEED));

        assertThat(state.board().size()).isEqualTo(5);
        assertThat(state.movesLimit()).isEqualTo(30);
        assertThat(state.movesUsed()).isZero();
        assertThat(state.score()).isZero();
        assertThat(tiles(state.board())).hasSize(Game.INITIAL_TILES);
        for (int tile : tiles(state.board())) {
            assertThat(tile).as("номинал стартовой плитки").isIn(1, 2);
        }
    }

    @Test
    @DisplayName("Крайние допустимые размеры поля дают рабочую партию")
    void boardSizeLimitsGiveWorkingGame() {
        GameState smallest = game(CampaignConfig.MIN_BOARD_SIZE, 30).newGame(new Random(SEED));
        GameState largest = game(CampaignConfig.MAX_BOARD_SIZE, 30).newGame(new Random(SEED));

        assertThat(tiles(smallest.board())).hasSize(Game.INITIAL_TILES);
        assertThat(tiles(largest.board())).hasSize(Game.INITIAL_TILES);
        assertThat(largest.board().size()).isEqualTo(CampaignConfig.MAX_BOARD_SIZE);
    }
}
