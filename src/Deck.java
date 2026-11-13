import java.util.Random;

public class Deck {

    // IVC
    private Card[] cards;
    private LinkedStack<Card> cardStack;
    private String[] suits = {"♠", "♥", "♦", "♣"};
    private String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    private Random random;
    private int deckSize = RuleConfig.getDeckSize();

    // create a deck of cards and shuffle it
    public Deck() {
        cards = new Card[deckSize];
        cardStack = new LinkedStack<>();
        random = new Random();
        int index = 0;
        for (String strSuit : suits) {
            for (String strRank : ranks) {
                cards[index] = new Card(strRank, strSuit);
                index++;
            }
        }
        shuffle();
    } // end Deck

    // shuffle the deck of cards
    public boolean shuffle() {
        for (int i = cards.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
        cardStack.clear();
        for (int i = 0; i < cards.length; i++) {
            cardStack.push(cards[i]);
        }
        return cardStack.size() == deckSize;
    }

    // deal a card from the top of the deck
    public Card dealCard() {
        if (cardStack.isEmpty()) {
            return null;                // deck is empty
        }
        return cardStack.pop();
    }

    // get the number of cards left in the deck
    public int getCardsLeft() {
        return cardStack.size();
    }

} // end class