package cs.vsu.ru.gordienko.hearts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/** Сохранение/загрузка состояния партии в JSON (между раздачами). */
public class SaveLoad {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static String toJson(Game g) { return GSON.toJson(g.state()); }

    public static Game fromJson(String json, Strategy... players) {
        Game.State s = GSON.fromJson(json, Game.State.class);
        Game g = new Game(s.seed(), players);
        g.restore(s);
        return g;
    }
}