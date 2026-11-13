public enum Suit {


    HEARTS("♥"),
    DIAMONDS("♦"),
    CLUBS("♣"),
    SPADES("♠");

    private final String symbol;

    Suit(String sSymbol) {
        symbol = sSymbol;
    }

    // getter methods
    public String getSymbol() {
        return symbol;
    }

} // end enum