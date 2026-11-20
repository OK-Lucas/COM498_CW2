import java.util.Scanner;
public class PayloadPursuit {

    // IVC
    private Deck deck;
    private Scanner input;

    // constructor
    public PayloadPursuit() {
        deck = new Deck();
        input = new Scanner(System.in);
    }

    public boolean playSingleRound() {

        deck.shuffle();                                 // fresh full deck for the round
        int target = RuleConfig.getInitialTarget();

        // user name
        System.out.println("Enter your Username:");
        String userName = input.nextLine().trim();
        while (!Player.userNameVerify(userName)) {
            System.out.println("Invalid username. Please enter a different username.");
            userName = input.nextLine().trim();
        }

        // greet user
        System.out.println("Welcome " + userName + "! Let's play Payload Pursuit!");
        Player player = new Player(userName);

        // display target and get guess
        System.out.println("Target: " + target);
        int guess = getGuess(player.getName());
        for (int i = 0; i < guess; i++) {
            player.addCard(deck.dealCard());
        }

        // display results and score
        int score = calcScore(player.getHandTotal(), target);
        System.out.println(player);
        System.out.println("Score: " + score);
        return true;
    }

    private int getGuess(String pName) {
        int guess = 0;
        boolean valid = false;

        while (!valid) {
            System.out.println(pName + ", how many cards do you want to draw? (1-" + deck.getCardsLeft() + ")");

            if (input.hasNextInt()) {
                guess = input.nextInt();

                if (guess >= 1 && guess <= deck.getCardsLeft()) {
                    valid = true;
                }
                else { System.out.println("Please enter a number between 1 and " + deck.getCardsLeft());}

            } // end outer if

            else {
                System.out.println("That's not a valid number, try again");
            } // end else


            input.nextLine();       // clears line
        } // end while
        return guess;
    }

    private int calcScore(int pTotal, int pTarget) {
        if (pTotal < pTarget) {
            return pTarget - pTotal; // undershoot
        } else if (pTotal > pTarget) {
            return RuleConfig.getOvershootMultiplier() * (pTotal - pTarget); // overshoot
        } else {
            return RuleConfig.getPerfectHitBonus(); // perfect hit
        }
    }

    // Level 2 - two players, one round
    public boolean playTwoPlayerRound() {
        return false;
    }

    // one player's turn: guess, draw, show hand + score
    private int playTurn(Player pPlayer, int pTarget) {
        return 0;               
    }

} // end class
