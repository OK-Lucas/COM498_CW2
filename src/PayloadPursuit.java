import java.util.Scanner;
import java.util.Random;
public class PayloadPursuit {

    // IVC
    private Deck deck;
    private Scanner input;
    private Random random;

    // constructor
    public PayloadPursuit() {
        deck = new Deck();
        input = new Scanner(System.in);
        random = new Random();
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

    // one player's turn: guess, draw, show hand + score
    private int playTurn(Player player, int target) {
        player.clearHand();   // empty hand

        // get guess and draw cards
        int guess = getGuess(player.getName());
        for (int i = 0; i < guess; i++) {
            player.addCard(deck.dealCard());
        }

        // calculate score and display results
        int score = calcScore(player.getHandTotal(), target);
        System.out.println(player);
        System.out.println(player.getName() + " scores " + score);
        return score;
    }

    // Level 1 - one player, one round
    public boolean playSingleRound() {
        deck.shuffle();                                 // fresh full deck for the round
        int target = RuleConfig.getInitialTarget();

        System.out.println("Welcome to Payload Pursuit!");

        // user name
        String userName = getUserName("");

        // greet user
        System.out.println("Welcome " + userName + "!");
        Player player = new Player(userName);

        // display target
        System.out.println("Your target is: " + target);


        // play round
        playTurn(player, target);

        return true;
    }

    // Level 2 - two players, one round
    public boolean playTwoPlayer() {
        deck.shuffle(); //new deck
        displayRules();
        int target = RuleConfig.getInitialTarget();

        System.out.println("Welcome to Payload Pursuit!");

        // two different usernames
        Player player1 = new Player(getUserName(""));
        Player player2 = new Player(getUserName(player1.getName()));

        // random first player
        Player first = player1;
        Player second = player2;
        if (random.nextBoolean()) {
            first = player2;
            second = player1;
        }

        // both players take a turn
        System.out.println("Your target is: " + target);
        System.out.println(first.getName() + " goes first");
        int firstScore = playTurn(first, target);
        int secondScore = playTurn(second, target);

        displayRoundWinner(first, firstScore, second, secondScore);
        return true;
    }

    // Level 3 - two players, multiple rounds
    public boolean playMatch() {
        // load players
        Player player1 = new Player(getUserName(""));
        Player player2 = new Player(getUserName(player1.getName()));

        // random first player
        Player first = player1;
        Player second = player2;
        if (random.nextBoolean()) {
            first = player2;
            second = player1;
        }

        // target and scores
        int target = RuleConfig.getInitialTarget();
        int firstTotalScore = 0;
        int secondTotalScore = 0;

        // play every round
        for (int round = 1; round <= RuleConfig.getRounds(); round++) {
            deck.shuffle();  // fresh deck every round

            // round info
            System.out.println("\n--- Round " + round + "-- \nTarget: " + target);
            System.out.println(first.getName() + " plays first!");

            // both players play their turn
            int firstCurScore = playTurn(first, target);
            int secondCurScore = playTurn(second, target);
            firstTotalScore += firstCurScore;
            secondTotalScore += secondCurScore;

            // round winner and total scores
            displayRoundWinner(first, firstCurScore, second, secondCurScore);
            System.out.println("Totals: " + first.getName() + " " + firstTotalScore + ", " + second.getName() + " " + secondTotalScore);
        } // end loop

        // match winner calculation
        System.out.println("\n--- Match Over ---");
        Player winner;
        if (firstTotalScore < secondTotalScore) {
            winner = first;

        }
        else if (secondTotalScore < firstTotalScore) {
            winner = second;

        }
        else {
            System.out.println("The match is a draw!");
            System.out.println("-- Final Scores --\n " + first.getName() + ": " + firstTotalScore + "\n " + second.getName() + ": " + secondTotalScore);
            return true;
        }

        //display match winner
        System.out.println("The match winner is: " + winner.getName() + "!");
        System.out.println("-- Final Scores --\n " + first.getName() + ": " + firstTotalScore + "\n " + second.getName() + ": " + secondTotalScore);

        return true;




    } // end playMatch


    private String getUserName(String pTakenName) {
        System.out.println("Enter your Username:");
        String userName = input.nextLine().trim();
        while (!Player.userNameVerify(userName) || userName.equalsIgnoreCase(pTakenName)) {
            System.out.println("Invalid username. Please enter a different username.");
            userName = input.nextLine().trim();
        }
        return userName;
    }

    private void displayRules() {
        System.out.println("The rules are as follows:");
        System.out.println("To win get as close to the target as possible.");
        System.out.println("Cards are ranked by values e.g. Q♥ = 10 -- 5♣ = 5 -- A♠ = 11");
        System.out.println("If you overshoot the target, your additional points are multiplied by 2.");
        System.out.println("If you hit the target exactly, you get a bonus of -4 points.");
        System.out.println("For example if the target is 50.... \n value of 60 = 20 points \n value of 40 = 10 points \n value of 50 = -4 points");
        System.out.println("--Lowest score wins!--");
    }

    // lowest score wins the round
    private void displayRoundWinner(Player pFirst, int pFirstScore, Player pSecond, int pSecondScore) {
        if (pFirstScore < pSecondScore) {
            System.out.println(pFirst.getName() + " wins the round!");
        } else if (pSecondScore < pFirstScore) {
            System.out.println(pSecond.getName() + " wins the round!");
        } else {
            System.out.println("It's a draw!");
        }
    }

} // end class