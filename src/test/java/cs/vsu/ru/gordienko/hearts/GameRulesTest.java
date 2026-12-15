package cs.vsu.ru.gordienko.hearts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GameRulesTest {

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
    void playerMustFollowSuit() {
        int leader = game.leader();

        game.play(leader, Game.TWO_CLUBS);

        int next = (leader + 1) % 4;

        List<Card> clubs = game.hand(next).stream()
                .filter(c -> c.suit() == Suit.CLUBS)
                .toList();

        assertFalse(clubs.isEmpty());
        assertEquals(clubs, game.legalMoves(next));
    }

    @Test
    void cannotIgnoreLeadingSuit() {
        int leader = game.leader();

        game.play(leader, Game.TWO_CLUBS);

        int next = (leader + 1) % 4;

        Card wrongCard = game.hand(next).stream()
                .filter(c -> c.suit() != Suit.CLUBS)
                .findFirst()
                .orElseThrow();

        assertThrows(IllegalArgumentException.class,
                () -> game.play(next, wrongCard));
    }

    @Test
    void trickIsClearedAfterFourMoves() {
        int leader = game.leader();

        for (int i = 0; i < 4; i++) {
            int player = (leader + i) % 4;
            Card card = game.legalMoves(player).get(0);
            game.play(player, card);
        }

        assertTrue(game.trick().isEmpty());
        assertEquals(4, game.played().size());
    }

    @Test
    void highestCardWinsTrick() {
        int leader = game.leader();
        int expectedWinner = leader;
        int highestRank = 0;

        for (int i = 0; i < 4; i++) {
            int player = (leader + i) % 4;
            Card card = game.legalMoves(player).get(0);

            if (card.suit() == Suit.CLUBS
                    && card.rank() > highestRank) {
                highestRank = card.rank();
                expectedWinner = player;
            }

            game.play(player, card);
        }

        assertEquals(expectedWinner, game.leader());
    }

    @Test
    void cannotLeadHeartsBeforeBroken() {
        int leader = game.leader();

        for (int i = 0; i < 4; i++) {
            int player = (leader + i) % 4;
            game.play(player, game.legalMoves(player).get(0));
        }

        int nextLeader = game.leader();

        assertFalse(game.heartsBroken());

        Card heart = game.hand(nextLeader).stream()
                .filter(c -> c.suit() == Suit.HEARTS)
                .findFirst()
                .orElseThrow();

        assertFalse(game.legalMoves(nextLeader).contains(heart));

        assertThrows(IllegalArgumentException.class,
                () -> game.play(nextLeader, heart));
    }

    @Test
    void cardsArePassedToTheLeft() {
        List<Card> before = game.hand(0);

        game.pass();

        List<Card> passed = new ArrayList<>(before);
        passed.removeAll(game.hand(0));

        assertEquals(3, passed.size());
        assertTrue(game.hand(1).containsAll(passed));
    }

    @Test
    void cardsArePassedToTheRight() {
        game.playRound();
        game.deal();

        List<Card> before = game.hand(0);

        game.pass();

        List<Card> passed = new ArrayList<>(before);
        passed.removeAll(game.hand(0));

        assertEquals(3, passed.size());
        assertTrue(game.hand(3).containsAll(passed));
    }

    @Test
    void fourthRoundHasNoPassing() {
        game.playRound();
        game.playRound();
        game.playRound();

        game.deal();

        List<List<Card>> before = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            before.add(game.hand(i));
        }

        game.pass();

        for (int i = 0; i < 4; i++) {
            assertEquals(before.get(i), game.hand(i));
        }
    }

    @Test
    void shootingTheMoon() {
        Game moonGame = new Game(13,
                new LowBot("Бот1"),
                new LowBot("Бот2"),
                new LowBot("Бот3"),
                new LowBot("Бот4"));

        moonGame.playRound();

        assertArrayEquals(
                new int[]{26, 0, 26, 26},
                moonGame.totals()
        );
    }

    @Test
    void gameDoesNotPrintToConsole() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output));

            game.playGame();

            assertTrue(game.isOver());
            assertEquals("", output.toString());
        } finally {
            System.setOut(originalOut);
        }
    }
}