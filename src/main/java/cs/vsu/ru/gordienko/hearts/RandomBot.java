package cs.vsu.ru.gordienko.hearts;

import java.util.*;

/** Бот, ходящий случайно (из допустимых). */
public class RandomBot implements Strategy {
    private final String name;
    private final Random rnd;

    public RandomBot(String name, long seed) {
        this.name = name;
        this.rnd = new Random(seed);
    }

    public String name() { return name; }

    public List<Card> choosePass(Game g, int p) {
        List<Card> h = new ArrayList<>(g.hand(p));
        Collections.shuffle(h, rnd);
        return h.subList(0, 3);
    }

    public Card choosePlay(Game g, int p, List<Card> legal) {
        return legal.get(rnd.nextInt(legal.size()));
    }
}