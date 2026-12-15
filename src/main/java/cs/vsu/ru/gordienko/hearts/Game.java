package cs.vsu.ru.gordienko.hearts;

import java.util.*;
import java.util.function.Consumer;

/**
 * Механика Червей. Ничего не печатает: события уходят в listener.
 * Раздача зависит только от (seed, номер раздачи) — партия воспроизводима.
 */
public class Game {

    public static final Card TWO_CLUBS = new Card(Suit.CLUBS, 2);
    public static final int LIMIT = 100;

    /** Сохраняемое состояние партии между раздачами. */
    public record State(
            long seed,
            int round,
            int[] total,
            long randomCalls
    ) { }

    private final long seed;
    private final GameLog log;
    private final GameRandom random;
    private final Strategy[] players;
    private Consumer<String> listener = s -> { };

    private int round;
    private final int[] total = new int[4];
    private final int[] roundPts = new int[4];
    private final List<List<Card>> hands = new ArrayList<>();
    private final List<Card> trick = new ArrayList<>();
    private final Set<Card> played = new HashSet<>();
    private int leader;
    private int tricksPlayed;
    private boolean broken;

    public Game(long seed, Strategy... players) {
        if (players.length != 4) throw new IllegalArgumentException("Нужно 4 игрока");
        this.seed = seed;
        this.log = new GameLog(seed);
        this.random = new GameRandom(seed * 31);
        this.players = players;
    }

    public void setListener(Consumer<String> listener) { this.listener = listener; }

    public List<Card> hand(int p) { return List.copyOf(hands.get(p)); }
    Random random() {
        return random;
    }
    public List<Card> trick() { return List.copyOf(trick); }
    public Set<Card> played() { return Set.copyOf(played); }
    public boolean heartsBroken() { return broken; }
    public int leader() { return leader; }
    public int[] totals() { return total.clone(); }
    public String name(int p) { return players[p].name(); }
    /** Возвращает журнал игровых событий. */
    public GameLog getLog() {
        return log;
    }

    public boolean isOver() { return Arrays.stream(total).max().getAsInt() >= LIMIT; }

    public int winner() {
        int w = 0;
        for (int i = 1; i < 4; i++) if (total[i] < total[w]) w = i;
        return w;
    }

    public int playGame() {
        while (!isOver()) playRound();
        emit("Партия окончена. Победитель: " + name(winner()));
        return winner();
    }

    public void playRound() {
        deal();
        pass();
        while (tricksPlayed < 13) {
            int p = (leader + trick.size()) % 4;
            play(p, players[p].choosePlay(this, p, legalMoves(p)));
        }
        scoreRound();
    }

    /** Раздача 13 карт каждому. */
    public void deal() {
        List<Card> deck = new ArrayList<>();
        for (Suit s : Suit.values())
            for (int r = 2; r <= 14; r++) deck.add(new Card(s, r));
        Collections.shuffle(deck, random);

        hands.clear();
        for (int p = 0; p < 4; p++) {
            List<Card> h = new ArrayList<>(deck.subList(p * 13, p * 13 + 13));
            h.sort(Card.HAND_ORDER);
            hands.add(h);
        }
        trick.clear();
        played.clear();
        Arrays.fill(roundPts, 0);
        tricksPlayed = 0;
        broken = false;
        setLeader();
        log.add(new GameEvent(
                GameEvent.Type.DEAL,
                -1,
                List.of(),
                random.getCalls()
        ));
        emit("--- Раздача " + (round + 1) + " ---");
    }

    /** Передача трёх карт: влево, вправо, напротив, без передачи (по кругу). */
    public void pass() {
        int shift = new int[]{1, 3, 2, 0}[round % 4];
        if (shift == 0) {
            emit("Передачи нет");
            return;
        }
        List<List<Card>> out = new ArrayList<>();
        for (int p = 0; p < 4; p++) {
            List<Card> c = players[p].choosePass(this, p);
            if (c.size() != 3 || new HashSet<>(c).size() != 3 || !hands.get(p).containsAll(c))
                throw new IllegalArgumentException("Недопустимая передача: " + c);
            out.add(c);
        }
        for (int p = 0; p < 4; p++) {
            log.add(new GameEvent(
                    GameEvent.Type.PASS,
                    p,
                    out.get(p),
                    random.getCalls()
            ));
        }
        for (int p = 0; p < 4; p++) hands.get(p).removeAll(out.get(p));
        for (int p = 0; p < 4; p++) hands.get((p + shift) % 4).addAll(out.get(p));
        hands.forEach(h -> h.sort(Card.HAND_ORDER));
        setLeader();
        emit("Передача на " + shift + " мест вперёд выполнена");
    }

    private void setLeader() {
        for (int p = 0; p < 4; p++)
            if (hands.get(p).contains(TWO_CLUBS)) leader = p;
    }

    /** Допустимые ходы игрока p. */
    public List<Card> legalMoves(int p) {
        List<Card> hand = hands.get(p);
        if (trick.isEmpty()) {
            if (tricksPlayed == 0) return List.of(TWO_CLUBS);
            if (!broken) {
                List<Card> nonHearts = hand.stream().filter(c -> c.suit() != Suit.HEARTS).toList();
                if (!nonHearts.isEmpty()) return nonHearts;
            }
            return List.copyOf(hand);
        }
        Suit lead = trick.get(0).suit();
        List<Card> follow = hand.stream().filter(c -> c.suit() == lead).toList();
        return follow.isEmpty() ? List.copyOf(hand) : follow;
    }

    /** Сделать ход. Недопустимый ход — IllegalArgumentException. */
    public void play(int p, Card c) {
        if (p != (leader + trick.size()) % 4) throw new IllegalArgumentException("Сейчас не ход игрока " + p);
        if (!legalMoves(p).contains(c)) throw new IllegalArgumentException("Недопустимый ход: " + c);
        hands.get(p).remove(c);
        trick.add(c);
        played.add(c);
        log.add(new GameEvent(
                GameEvent.Type.PLAY,
                p,
                List.of(c),
                random.getCalls()
        ));
        emit(name(p) + " ходит " + c);
        if (c.suit() == Suit.HEARTS && !broken) {
            broken = true;
            emit("Черви пробиты");
        }
        if (trick.size() == 4) finishTrick();
    }

    private void finishTrick() {
        Suit lead = trick.get(0).suit();
        int best = 0;
        for (int i = 1; i < 4; i++) {
            Card c = trick.get(i);
            if (c.suit() == lead && c.rank() > trick.get(best).rank()) best = i;
        }
        int winner = (leader + best) % 4;
        int pts = trick.stream().mapToInt(Card::points).sum();
        roundPts[winner] += pts;
        emit("Взятку берёт " + name(winner) + " (+" + pts + ")");
        leader = winner;
        trick.clear();
        tricksPlayed++;
    }

    private void scoreRound() {
        int shooter = -1;
        for (int p = 0; p < 4; p++) if (roundPts[p] == 26) shooter = p;
        for (int p = 0; p < 4; p++) {
            if (shooter < 0) total[p] += roundPts[p];
            else total[p] += (p == shooter) ? 0 : 26;
        }
        if (shooter >= 0) emit(name(shooter) + " забрал всё! Соперники +26");
        round++;
        log.add(new GameEvent(
                GameEvent.Type.ROUND_END,
                -1,
                List.of(),
                random.getCalls()
        ));
        emit("Счёт: " + Arrays.toString(total));
    }

    private void emit(String s) { listener.accept(s); }

    /** Возвращает состояние партии между раздачами. */
    public State state() {
        return new State(
                seed,
                round,
                total.clone(),
                random.getCalls()
        );
    }

    /** Восстанавливает состояние партии между раздачами. */
    void restore(State s) {
        round = s.round();

        System.arraycopy(s.total(), 0, total, 0, 4);

        random.restore(seed * 31, s.randomCalls());
    }
}
