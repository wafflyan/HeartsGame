package cs.vsu.ru.gordienko.hearts;

import java.util.ArrayList;
import java.util.List;

/** Журнал игровых событий. */
public class GameLog {

    private final long seed;
    private final List<GameEvent> events = new ArrayList<>();

    public GameLog(long seed) {
        this.seed = seed;
    }

    /** Добавляет событие в журнал. */
    void add(GameEvent event) {
        events.add(event);
    }

    /** Возвращает начальное зерно генератора. */
    public long getSeed() {
        return seed;
    }

    /** Возвращает список произошедших событий. */
    public List<GameEvent> getEvents() {
        return List.copyOf(events);
    }

    /** Возвращает количество событий. */
    public int size() {
        return events.size();
    }
}