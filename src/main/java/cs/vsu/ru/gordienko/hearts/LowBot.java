package cs.vsu.ru.gordienko.hearts;

import java.util.*;

/** Простой бот: ходит младшими, избавляется от дамы пик и старших карт. Выбор карты — через оценки. */
public class LowBot implements Strategy {
    private final String name;

    public LowBot(String name) { this.name = name; }

    public String name() { return name; }

    /** Насколько опасно держать карту (чем больше, тем лучше её сбросить). */
    protected int danger(Game g, int p, Card c) {
        if (c.equals(Card.QUEEN_SPADES)) return 100;
        if (c.suit() == Suit.HEARTS) return 50 + c.rank();
        return c.rank();
    }

    /** Цена хода картой при заходе (чем меньше, тем охотнее заходим). */
    protected int leadCost(Game g, int p, Card c) {
        return c.rank() + (c.suit() == Suit.HEARTS ? 100 : 0);
    }

    public List<Card> choosePass(Game g, int p) {
        return g.hand(p).stream()
                .sorted(Comparator.comparingInt((Card c) -> danger(g, p, c)).reversed())
                .limit(3).toList();
    }

    public Card choosePlay(Game g, int p, List<Card> legal) {
        List<Card> trick = g.trick();
        if (trick.isEmpty())                                   // заход
            return Collections.min(legal, Comparator.comparingInt(c -> leadCost(g, p, c)));

        Suit lead = trick.get(0).suit();
        List<Card> follow = legal.stream().filter(c -> c.suit() == lead).toList();
        if (follow.isEmpty())                                  // нет масти — сбрасываем опасное
            return Collections.max(legal, Comparator.comparingInt(c -> danger(g, p, c)));

        int top = trick.stream().filter(c -> c.suit() == lead).mapToInt(Card::rank).max().getAsInt();
        return follow.stream()
                .filter(c -> c.rank() < top)                   // стараемся не брать взятку
                .max(Comparator.comparingInt(Card::rank))
                .orElseGet(() -> Collections.min(follow, Comparator.comparingInt(Card::rank)));
    }
}
