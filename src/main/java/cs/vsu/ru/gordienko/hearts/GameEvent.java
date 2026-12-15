package cs.vsu.ru.gordienko.hearts;

import java.util.List;

/** Событие, произошедшее во время игры. */
public record GameEvent(
        Type type,
        int player,
        List<Card> cards,
        long randomCalls
) {

    /** Тип игрового события. */
    public enum Type {
        DEAL,
        PASS,
        PLAY,
        ROUND_END
    }

    /** Защищает список карт от последующих изменений. */
    public GameEvent {
        cards = List.copyOf(cards);
    }
}