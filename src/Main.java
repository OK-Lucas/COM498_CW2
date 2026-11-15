// COM498 CW2 - Payload Pursuit
// Variant C (student number ends in 6) - all values in RuleConfig

public class Main {

    public static void main(String[] args) {
        Deck testDeck = new Deck();
        Player testPlayer = new Player("Lucas");
        for (int i = 0; i < 5; i++) {
            testPlayer.addCard(testDeck.dealCard());
        }
        System.out.println(testPlayer);
        System.out.println("Cards in hand: " + testPlayer.getNumCards() + ", cards left in deck: " + testDeck.getCardsLeft());
        System.out.println("Add null card: " + testPlayer.addCard(null));
        System.out.println("Clear hand: " + testPlayer.clearHand() + ", " + testPlayer);
        // testing code so far REMOVE LATER
    } // end main

} // end class