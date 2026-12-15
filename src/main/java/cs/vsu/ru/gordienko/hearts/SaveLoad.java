package cs.vsu.ru.gordienko.hearts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Сохранение и загрузка партии в формате JSON между раздачами. */
public class SaveLoad {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    /** Преобразует состояние игры в JSON. */
    public static String toJson(Game g) {
        return GSON.toJson(g.state());
    }

    /** Восстанавливает игру из JSON. */
    public static Game fromJson(String json, Strategy... players) {
        Game.State s = GSON.fromJson(json, Game.State.class);

        Game g = new Game(s.seed(), players);
        g.restore(s);

        return g;
    }

    /** Сохраняет игру в файл. */
    public static void save(Game g, String filename)
            throws IOException {

        Files.writeString(Path.of(filename), toJson(g));
    }

    /** Загружает игру из файла. */
    public static Game load(String filename, Strategy... players)
            throws IOException {

        String json = Files.readString(Path.of(filename));

        return fromJson(json, players);
    }
}