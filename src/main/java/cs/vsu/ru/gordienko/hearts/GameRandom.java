package cs.vsu.ru.gordienko.hearts;

import java.util.Random;

/**
 * Генератор случайных чисел с возможностью
 * восстановления последовательности.
 */
public class GameRandom extends Random {

    private long calls;

    public GameRandom(long seed) {
        super(seed);
    }

    @Override
    protected int next(int bits) {
        calls++;
        return super.next(bits);
    }

    /** Возвращает количество обращений к генератору. */
    public long getCalls() {
        return calls;
    }

    /** Восстанавливает позицию в последовательности. */
    public void restore(long seed, long calls) {
        setSeed(seed);
        this.calls = 0;

        for (long i = 0; i < calls; i++) {
            next(32);
        }
    }
}