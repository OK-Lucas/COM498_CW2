public class Player {

    // IVC
    private String name;
    private Card[] hand;
    private int numCards;

    // constructor
    public Player(String pName) {
        name = pName;
        hand = new Card[RuleConfig.getDeckSize()];
        numCards = 0;
    } // end Player

    // false if the name is blank or too long
    public static boolean userNameVerify(String pName) {
        if (pName.isEmpty() || pName.length() > RuleConfig.getMaxUserName()) {
            return false;
        }
        return true;
    }

    // add a card to the player's hand
    public boolean addCard(Card pCard) {
        // deck is empty or hand is full
        if (pCard == null || numCards >= hand.length) {
            return false;
        }
        hand[numCards] = pCard;
        numCards++;
        return true;
    }

    // clear the player's hand
    public boolean clearHand() {
        numCards = 0;
        return numCards == 0;
    }

    // aces in players hand
    public int getNumAces() {
        int aces = 0;
        for (int i = 0; i < numCards; i++) {
            if (hand[i].getIsAce()) {
                aces++;
            }
        }
        return aces;
    }

    // getter methods
    public String getName() {
        return name;
    }

    public int getNumCards() {
        return numCards;
    }

    public int getHandTotal() {
        int total = 0;
        for (int i = 0; i < numCards; i++) {
            total += hand[i].getValue();
        }
        return total;
    }
    // end getter methods



    @Override
    public String toString() {
        String result = name + ":";
        for (int i = 0; i < numCards; i++) {
            result += " " + hand[i];        // uses Card's toString(), e.g. A♦
        }
        result += " = " + getHandTotal();
        return result;
    }

} // end class