package cs.vsu.ru.gordienko.hearts;

/** Масть. Порядок констант = порядок сортировки руки. */
public enum Suit {
    CLUBS("♣"), DIAMONDS("♦"), SPADES("♠"), HEARTS("♥");

    private final String symbol;

    Suit(String symbol) { this.symbol = symbol; }

    public String symbol() { return symbol; }
}