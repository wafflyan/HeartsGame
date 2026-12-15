package cs.vsu.ru.gordienko.hearts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(123,
                new LowBot("Бот1"),
                new LowBot("Бот2"),
                new LowBot("Бот3"),
                new LowBot("Бот4"));

        game.deal();
    }

    @Test
    void eachPlayerGetsThirteenCards() {
        for (int i = 0; i < 4; i++) {
            assertEquals(13, game.hand(i).size());
        }
    }

    @Test
    void deckContainsUniqueCards() {
        Set<Card> cards = new HashSet<>();

        for (int i = 0; i < 4; i++) {
            cards.addAll(game.hand(i));
        }

        assertEquals(52, cards.size());
    }

    @Test
    void handIsSorted() {
        for (int i = 0; i < 4; i++) {
            List<Card> hand = game.hand(i);
            List<Card> sorted = new ArrayList<>(hand);

            sorted.sort(Card.HAND_ORDER);

            assertEquals(sorted, hand);
        }
    }

    @Test
    void sameSeedGivesSameDeal() {
        Game secondGame = new Game(123,
                new LowBot("Бот1"),
                new LowBot("Бот2"),
                new LowBot("Бот3"),
                new LowBot("Бот4"));

        secondGame.deal();

        for (int i = 0; i < 4; i++) {
            assertEquals(game.hand(i), secondGame.hand(i));
        }
    }

    @Test
    void leaderHasTwoOfClubs() {
        int leader = game.leader();

        assertTrue(game.hand(leader).contains(Game.TWO_CLUBS));
    }

    @Test
    void firstMoveMustBeTwoOfClubs() {
        int leader = game.leader();

        assertEquals(List.of(Game.TWO_CLUBS),
                game.legalMoves(leader));
    }

    @Test
    void cannotPlayOutOfTurn() {
        int player = (game.leader() + 1) % 4;

        assertThrows(IllegalArgumentException.class,
                () -> game.play(player, Game.TWO_CLUBS));
    }

    @Test
    void cannotStartWithAnotherCard() {
        int leader = game.leader();

        Card wrongCard = game.hand(leader).stream()
                .filter(c -> !c.equals(Game.TWO_CLUBS))
                .findFirst()
                .orElseThrow();

        assertThrows(IllegalArgumentException.class,
                () -> game.play(leader, wrongCard));
    }

    @Test
    void playedCardIsRemovedFromHand() {
        int leader = game.leader();

        game.play(leader, Game.TWO_CLUBS);

        assertEquals(12, game.hand(leader).size());
        assertFalse(game.hand(leader).contains(Game.TWO_CLUBS));
    }

    // 10. Сыгранная карта попадает во взятку
    @Test
    void playedCardIsAddedToTrick() {
        game.play(game.leader(), Game.TWO_CLUBS);

        assertEquals(1, game.trick().size());
        assertTrue(game.trick().contains(Game.TWO_CLUBS));
    }

    // 11. В начале раздачи черви не пробиты
    @Test
    void heartsAreNotBrokenInitially() {
        assertFalse(game.heartsBroken());
    }

    // 12. После передачи у каждого остаётся 13 карт
    @Test
    void passingKeepsThirteenCards() {
        game.pass();

        for (int i = 0; i < 4; i++) {
            assertEquals(13, game.hand(i).size());
        }
    }

    // 13. Нельзя создать игру с тремя игроками
    @Test
    void gameRequiresFourPlayers() {
        assertThrows(IllegalArgumentException.class,
                () -> new Game(123,
                        new LowBot("Бот1"),
                        new LowBot("Бот2"),
                        new LowBot("Бот3")));
    }

    // 14. Полная партия с фиксированным зерном
    @Test
    void fullGameWithFixedSeed() {
        Game secondGame = new Game(123,
                new LowBot("Бот1"),
                new LowBot("Бот2"),
                new LowBot("Бот3"),
                new LowBot("Бот4"));

        int winner = game.playGame();
        int secondWinner = secondGame.playGame();

        assertTrue(game.isOver());
        assertEquals(winner, secondWinner);
        assertArrayEquals(game.totals(), secondGame.totals());

        int maxScore = Arrays.stream(game.totals())
                .max()
                .orElseThrow();

        int minScore = Arrays.stream(game.totals())
                .min()
                .orElseThrow();

        assertTrue(maxScore >= 100);
        assertEquals(minScore, game.totals()[winner]);
    }
}