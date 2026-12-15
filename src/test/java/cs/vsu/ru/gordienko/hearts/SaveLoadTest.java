package cs.vsu.ru.gordienko.hearts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SaveLoadTest {

    private Strategy[] createPlayers() {
        return new Strategy[]{
                new RandomBot("Бот1"),
                new LowBot("Бот2"),
                new TrackingBot("Бот3"),
                new LowBot("Бот4")
        };
    }

    @Test
    void scoreIsRestored() {
        Game game = new Game(123, createPlayers());

        game.playRound();

        String json = SaveLoad.toJson(game);

        Game loaded = SaveLoad.fromJson(json, createPlayers());

        assertArrayEquals(game.totals(), loaded.totals());
    }

    @Test
    void roundIsRestored() {
        Game game = new Game(123, createPlayers());

        game.playRound();
        game.playRound();

        String json = SaveLoad.toJson(game);

        Game loaded = SaveLoad.fromJson(json, createPlayers());

        assertEquals(2, loaded.state().round());
    }

    @Test
    void nextDealIsIdentical() {
        Game game = new Game(123, createPlayers());

        game.playRound();

        String json = SaveLoad.toJson(game);

        Game loaded = SaveLoad.fromJson(json, createPlayers());

        game.deal();
        loaded.deal();

        for (int i = 0; i < 4; i++) {
            assertEquals(game.hand(i), loaded.hand(i));
        }
    }

    @Test
    void gameContinuesCorrectly() {
        Game game = new Game(123, createPlayers());

        game.playRound();
        game.playRound();

        String json = SaveLoad.toJson(game);

        Game loaded = SaveLoad.fromJson(json, createPlayers());

        int winner1 = game.playGame();
        int winner2 = loaded.playGame();

        assertEquals(winner1, winner2);
        assertArrayEquals(game.totals(), loaded.totals());
    }

    @Test
    void saveAndLoadFile(@TempDir Path tempDir)
            throws IOException {

        Game game = new Game(123, createPlayers());

        game.playRound();

        String filename = tempDir.resolve("save.json").toString();

        SaveLoad.save(game, filename);

        Game loaded = SaveLoad.load(filename, createPlayers());

        assertArrayEquals(game.totals(), loaded.totals());

        assertEquals(game.state().round(),
                loaded.state().round());
    }
}