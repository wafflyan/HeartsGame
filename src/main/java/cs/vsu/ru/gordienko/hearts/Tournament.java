package cs.vsu.ru.gordienko.hearts;

import java.util.*;
import java.util.stream.*;

/** Турнир: N партий между ботами, статистика по стратегиям (Stream API). */
public class Tournament {

    record Score(String name, int points, boolean win) { }

    static List<Score> playOne(int i) {
        List<Strategy> seats = new ArrayList<>(List.of(
                new RandomBot("Random", i), new LowBot("Low"),
                new TrackingBot("Tracking-A"), new TrackingBot("Tracking-B")));
        Collections.rotate(seats, i % 4);                    // честно меняем места
        Game g = new Game(i, seats.toArray(new Strategy[0]));
        g.playGame();
        int[] t = g.totals();
        int min = Arrays.stream(t).min().getAsInt();
        return IntStream.range(0, 4)
                .mapToObj(p -> new Score(seats.get(p).name(), t[p], t[p] == min))
                .toList();
    }

    public static void run(int games) {
        List<Score> all = IntStream.range(0, games).parallel()
                .boxed().flatMap(i -> playOne(i).stream()).toList();

        Map<String, Double> avg = all.stream()
                .collect(Collectors.groupingBy(Score::name, TreeMap::new, Collectors.averagingInt(Score::points)));
        Map<String, Long> wins = all.stream().filter(Score::win)
                .collect(Collectors.groupingBy(Score::name, Collectors.counting()));

        System.out.println("Партий: " + games);
        avg.forEach((n, a) -> System.out.printf("%-12s средний счёт %.1f, побед %d%n", n, a, wins.getOrDefault(n, 0L)));
    }
}
