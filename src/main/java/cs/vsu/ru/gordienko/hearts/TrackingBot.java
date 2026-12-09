package cs.vsu.ru.gordienko.hearts;

/** Как LowBot, но следит за вышедшими картами: пока дама пик не вышла, старшие пики опасны. */
public class TrackingBot extends LowBot {

    public TrackingBot(String name) { super(name); }

    private boolean spadesDangerous(Game g, int p) {
        return !g.played().contains(Card.QUEEN_SPADES) && !g.hand(p).contains(Card.QUEEN_SPADES);
    }

    private boolean highSpade(Card c) { return c.suit() == Suit.SPADES && c.rank() >= 13; }

    @Override
    protected int danger(Game g, int p, Card c) {
        if (highSpade(c) && spadesDangerous(g, p)) return 90;   // A♠/K♠ могут «съесть» даму
        return super.danger(g, p, c);
    }

    @Override
    protected int leadCost(Game g, int p, Card c) {
        int cost = super.leadCost(g, p, c);
        if (highSpade(c) && spadesDangerous(g, p)) cost += 50;  // не заходим старшими пиками
        return cost;
    }
}