public class Player {

    // IVC
    private String name;
    private Card[] hand;
    private int numCards;
    private int wins;
    private int matchesPlayed;
    private boolean isBot;

    // constructor
    public Player(String pName) {
        name = pName;
        hand = new Card[RuleConfig.getDeckSize()];
        numCards = 0;
        wins = 0;
        matchesPlayed = 0;
        isBot = false;
    } // end Player

    // constructor for bot players
    public Player(String pName, boolean pIsBot) {
        name = pName;
        hand = new Card[RuleConfig.getDeckSize()];
        numCards = 0;
        wins = 0;
        matchesPlayed = 0;
        isBot = pIsBot;
    } // end Player

    // constructor for players loaded from the save file
    public Player(String pName, int pWins, int pMatchesPlayed) {
        name = pName;
        hand = new Card[RuleConfig.getDeckSize()];
        numCards = 0;
        wins = pWins;
        matchesPlayed = pMatchesPlayed;
        isBot = false;
    } // end Player

    // false if the name is blank, too long, has a comma (commas split the save file)
    // or is a name the bots use (Computer, BotPlayer...)
    public static boolean userNameVerify(String pName) {
        if (pName.isEmpty() || pName.length() > RuleConfig.getMaxUserName() || pName.contains(",")) {
            return false;
        }
        if (pName.equalsIgnoreCase("Computer") || pName.toLowerCase().startsWith("botplayer")) {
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

    // add one win to the player's tally
    public boolean addWin() {
        wins++;
        return true;
    }

    // add one match played
    public boolean addMatch() {
        matchesPlayed++;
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

    public int getWins() {
        return wins;
    }

    public int getMatchesPlayed() {
        return matchesPlayed;
    }

    public double getWinPercentage() {
        // no matches yet - avoid dividing by zero
        if (matchesPlayed == 0) {
            return 0;
        }
        return (wins * 100.0) / matchesPlayed;
    }

    public boolean getIsBot() {
        return isBot;
    }
    // end getter methods



    @Override
    public String toString() {
        String result = name + ":";
        for (int i = 0; i < numCards; i++) {
            // uses Card's toString(), e.g. A♦
            result += " " + hand[i];
        }
        result += " = " + getHandTotal();
        return result;
    }

} // end class