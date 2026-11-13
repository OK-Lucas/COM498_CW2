import java.util.Random;

public class Deck {

    private Card[] cards;
    private LinkedStack<Card> drawPile;
    private Suit[] suits;
    private Rank[] ranks;
    private Random random;
    private int deckSize = 52;

    public Deck() {
        cards = new Card[deckSize];
        drawPile = new LinkedStack<>();
        suits = Suit.values();
        ranks = Rank.values();
        random = new Random();
        int index = 0;
        for (Suit suit : suits) {
            for (Rank rank : ranks) {
                cards[index] = new Card(rank, suit);
                index++;
            }
        }
        shuffle();
    } // end Deck


    public boolean shuffle() {
        for (int i = cards.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
        drawPile.clear();
        for (int i = 0; i < cards.length; i++) {
            drawPile.push(cards[i]);
        }
        return drawPile.size() == deckSize;
    }

    public Card dealCard() {
        if (drawPile.isEmpty()) {
            return null;                // deck is empty
        }
        return drawPile.pop();
    }

    public int getCardsLeft() {
        return drawPile.size();
    }

} // end class