public class Card {

    // IVC
    private String rank;
    private String suit;

    // constructor
    public Card(String cRank, String cSuit) {
        rank = cRank;
        suit = cSuit;
    } // end Card

    // getter methods
    public String getRank() {
        return rank;
    }

    public String getSuit() {
        return suit;
    }

    public int getValue() {
        if (rank.equals("A")) {
            return 11;
        } else if (rank.equals("J") || rank.equals("Q") || rank.equals("K")) {
            return 10;
        } else {
            return Integer.parseInt(rank);
        }
    }

    public boolean getIsAce() {
        return rank.equals("A");
    }
    // end getter methods

    @Override
    public String toString() {
        // The card value e.g. Q♥
        return rank + suit;
    }

} // end class