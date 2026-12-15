package cs.vsu.ru.gordienko.hearts;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Test
    void heartGivesOnePoint() {
        Card card = new Card(Suit.HEARTS, 5);

        assertEquals(1, card.points());
    }

    @Test
    void queenOfSpadesGivesThirteenPoints() {
        Card card = new Card(Suit.SPADES, 12);

        assertEquals(13, card.points());
    }

    @Test
    void ordinaryCardGivesZeroPoints() {
        Card card = new Card(Suit.CLUBS, 8);

        assertEquals(0, card.points());
    }

    @Test
    void cardsAreComparedByRank() {
        Card first = new Card(Suit.CLUBS, 3);
        Card second = new Card(Suit.CLUBS, 10);

        assertTrue(first.compareTo(second) < 0);
    }

    @Test
    void cardsAreComparedBySuit() {
        Card first = new Card(Suit.CLUBS, 14);
        Card second = new Card(Suit.HEARTS, 2);

        assertTrue(first.compareTo(second) < 0);
    }

    @Test
    void totalPenaltyPointsAreTwentySix() {
        int points = 0;

        for (Suit suit : Suit.values()) {
            for (int rank = 2; rank <= 14; rank++) {
                Card card = new Card(suit, rank);
                points += card.points();
            }
        }

        assertEquals(26, points);
    }
}