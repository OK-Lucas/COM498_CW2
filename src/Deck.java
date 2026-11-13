import java.util.Random;

public class Deck {

    private LinkedStack<Card> cards;
    private Random random;
    private Suit[] suits;
    private Rank[] ranks;

    public Deck() {
        cards = new LinkedStack<>();
        random = new Random();
        suits = Suit.values();
        ranks = Rank.values();
        restock();
    } //

    public boolean restock() {
        suits = Suit.values();
        ranks = Rank.values();

    }




} // end class
