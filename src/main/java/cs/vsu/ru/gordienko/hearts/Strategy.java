package cs.vsu.ru.gordienko.hearts;

import java.util.List;

/** Паттерн «стратегия»: так игрок (бот или человек) принимает решения. */
public interface Strategy {
    String name();

    /** Выбрать 3 карты для передачи. */
    List<Card> choosePass(Game game, int player);

    /** Выбрать карту для хода из допустимых. */
    Card choosePlay(Game game, int player, List<Card> legal);
}

