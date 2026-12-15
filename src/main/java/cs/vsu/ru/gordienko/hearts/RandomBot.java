package cs.vsu.ru.gordienko.hearts;

import java.util.*;

/** Бот, выбирающий случайный допустимый ход. */
public class RandomBot implements Strategy {

    private final String name;

    public RandomBot(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public List<Card> choosePass(Game g, int p) {
        List<Card> h = new ArrayList<>(g.hand(p));

        Collections.shuffle(h, g.random());

        return h.subList(0, 3);
    }

    public Card choosePlay(Game g, int p, List<Card> legal) {
        return legal.get(g.random().nextInt(legal.size()));
    }
}