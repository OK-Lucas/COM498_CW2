public class Card {

    private Rank rank;
    private Suit suit;

    public Card(Rank cRank, Suit cSuit) {
        rank = cRank;
        suit = cSuit;
    } // end Card


    // getter methods
    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public int getValue() {
        return rank.getValue();
    }

    public boolean getIsAce() {
        return rank == Rank.ACE;
    }
    // end getter methods

    @Override
    public String toString() {
        return rank.getLabel() + suit.getSymbol(); //The card value e.g. Q♥
    }


} // end class
