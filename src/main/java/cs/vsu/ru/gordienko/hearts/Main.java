package cs.vsu.ru.gordienko.hearts;

public class Main {
    /** Запуск: без аргументов — игра с ботами; "tournament" — турнир на 1000 партий; число — зерно. */
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("tournament")) {
            Tournament.run(1000);
            return;
        }
        long seed = args.length > 0 ? Long.parseLong(args[0]) : System.nanoTime();
        Game g = new Game(seed, new ConsoleStrategy("Вы"),
                new TrackingBot("Бот1"), new LowBot("Бот2"), new TrackingBot("Бот3"));
        g.setListener(System.out::println);
        g.playGame();
//        System.out.println(SaveLoad.toJson(g));
    }
}