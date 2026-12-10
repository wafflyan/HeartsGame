package cs.vsu.ru.gordienko.hearts;

import java.util.*;

/** Человек за консолью. Это слой вывода: печатать здесь можно. */
public class ConsoleStrategy implements Strategy {
    private final String name;
    private final Scanner in = new Scanner(System.in);

    public ConsoleStrategy(String name) { this.name = name; }

    public String name() { return name; }

    public List<Card> choosePass(Game g, int p) {
        List<Card> hand = g.hand(p);
        while (true) {
            System.out.println("Ваша рука: " + numbered(hand));
            System.out.print("Выберите 3 карты для передачи (номера через пробел): ");
            try {
                Set<Integer> idx = new LinkedHashSet<>();
                for (int i = 0; i < 3; i++) idx.add(in.nextInt());
                if (idx.size() == 3) return idx.stream().map(i -> hand.get(i - 1)).toList();
            } catch (RuntimeException e) {
                in.nextLine();
            }
            System.out.println("Неверный ввод");
        }
    }

    public Card choosePlay(Game g, int p, List<Card> legal) {
        System.out.println("Взятка: " + g.trick() + "  Рука: " + g.hand(p));
        while (true) {
            System.out.println("Можно сходить: " + numbered(legal));
            System.out.print("Ваш ход (номер): ");
            try {
                return legal.get(in.nextInt() - 1);
            } catch (RuntimeException e) {
                in.nextLine();
                System.out.println("Неверный ввод");
            }
        }
    }

    private static String numbered(List<Card> cards) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) sb.append(i + 1).append(")").append(cards.get(i)).append("  ");
        return sb.toString();
    }
}
