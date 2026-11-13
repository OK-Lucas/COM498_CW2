public enum Suit {


    HEARTS("♥"),
    DIAMONDS("♦"),
    CLUBS("♣"),
    SPADES("♠");

    private final String symbol;

    Suit(String cSymbol) {
        symbol = cSymbol;
    }

    // getter methods
    public String getSymbol() {
        return symbol;
    }

} // end enum