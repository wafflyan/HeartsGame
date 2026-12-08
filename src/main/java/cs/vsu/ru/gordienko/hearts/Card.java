package cs.vsu.ru.gordienko.hearts;

import java.util.Comparator;

/** Карта: масть и ранг (2....14, где 11=J, 12=Q, 13=K, 14=A). */
public record Card(Suit suit, int rank) implements Comparable<Card> {

    public static final Card QUEEN_SPADES = new Card(Suit.SPADES, 12);

    /** Порядок в руке: сначала масть, потом ранг. */
    public static final Comparator<Card> HAND_ORDER =
            Comparator.comparing(Card::suit).thenComparingInt(Card::rank);

    /** Штрафные очки: черва = 1, дама пик = 13. */
    public int points() {
        if (suit == Suit.HEARTS) return 1;
        return equals(QUEEN_SPADES) ? 13 : 0;
    }

    @Override
    public int compareTo(Card o) { return HAND_ORDER.compare(this, o); }

    @Override
    public String toString() {
        String r = switch (rank) {
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            case 14 -> "A";
            default -> String.valueOf(rank);
        };
        return r + suit.symbol();
    }
}
