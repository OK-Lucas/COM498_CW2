import java.util.Scanner;
import java.util.Random;
public class PayloadPursuit {

    // IVC
    private Deck deck;
    private Leaderboard leaderboard;
    private Scanner input;
    private Random random;
    private int lastGuess;
    // true while a simulation runs - no pauses or bot messages
    private boolean simulating;
    // milliseconds between steps
    private static final int pauseTime = 800;
    // milliseconds between each card
    private static final int cardPauseTime = 600;

    // constructor
    public PayloadPursuit() {
        deck = new Deck();
        input = new Scanner(System.in);
        random = new Random();
        leaderboard = new Leaderboard();
    }

    // constructor used by the menu
    public PayloadPursuit(Scanner pInput, Leaderboard pLeaderboard) {
        deck = new Deck();
        input = pInput;
        random = new Random();
        leaderboard = pLeaderboard;
    }

    // check if player exists or makes one
    private Player loadPlayer(String pName) {
        // does player exist
        Player player = leaderboard.searchPlayer(pName);

        // make player if not found
        if (player == null) {
            player = new Player(pName);
            if (leaderboard.addPlayer(player)) {
                System.out.println("Welcome, " + pName + "!");
            } else {
                // leaderboard full - still play, but the result isn't kept
                System.out.println("Welcome, " + pName + "! The leaderboard is full, so this game won't be saved.");
            }
        } else {
            // player found
            System.out.println("Welcome back, " + player.getName() + "! \nWins so far: " + player.getWins());
        }
        return player;
    }


    // get a valid guess from the user
    private int getGuess(String pName) {
        int guess = 0;
        boolean valid = false;

        while (!valid) {
            int maxGuess = deck.getCardsLeft();
            if (deck.getCardsLeft() == RuleConfig.getDeckSize()) {
                // first player - capped at half the deck
                maxGuess = RuleConfig.getMaxHand();
            }
            System.out.println(pName + ", how many cards do you want to draw? (1-" + maxGuess + ")");

            if (input.hasNextInt()) {
                guess = input.nextInt();

                if (guess >= 1 && guess <= maxGuess) {
                    valid = true;
                }
                else { System.out.println("Please enter a number between 1 and " + maxGuess);}

            } // end outer if

            else {
                System.out.println("That's not a valid number, try again");
            } // end else


            // clears line
            input.nextLine();
        } // end while

        return guess;
    }

    // calculates score for round
    int calcScore(int pTotal, int pTarget) {
        if (pTotal < pTarget) {
            // undershoot
            return pTarget - pTotal;
        } else if (pTotal > pTarget) {
            // overshoot
            return RuleConfig.getOvershootMultiplier() * (pTotal - pTarget);
        } else {
            // perfect hit
            return RuleConfig.getPerfectHitBonus();
        }
    }

    // one player's turn: guess, draw, show hand + score
    private int playTurn(Player player, int target) {
        // empty hand
        player.clearHand();

        // get guess and draw cards
        int guess;
        if (player.getIsBot()) {
            // bot picks
            guess = getBotGuess(player.getName());
        } else {
            // person types
            guess = getGuess(player.getName());
        }

        // remembered for the bot going second
        lastGuess = guess;

        // deal the cards one at a time
        System.out.print(player.getName() + ":");
        for (int i = 0; i < guess; i++) {
            Card card = deck.dealCard();
            player.addCard(card);
            System.out.print(" " + card);
            pause(cardPauseTime);
        }
        System.out.println(" = " + player.getHandTotal());

        // calculate score and display results
        int total = getAceValue(player, target);
        int score = calcScore(total, target);
        if (total != player.getHandTotal()) {
            System.out.println("Ace optimised: " + player.getHandTotal() + " -> " + total);
        }
        System.out.println(player.getName() + " scores " + score);
        // gap after each turn
        System.out.println();
        pause(pauseTime);
        return score;
    }

    // Level 1 - one player, one round
    public boolean playSingleRound() {
        // fresh full deck for the round
        deck.shuffle();
        int target = RuleConfig.getInitialTarget();

        System.out.println("Welcome to Payload Pursuit!");

        // load player (added to the leaderboard if new)
        Player player = loadPlayer(getUserName(""));

        // display target
        System.out.println("Your target is: " + target);


        // play round
        playTurn(player, target);

        return true;
    }

    // Level 2 - two players, one round
    public boolean playTwoPlayer() {
        // new deck
        deck.shuffle();
        int target = RuleConfig.getInitialTarget();

        System.out.println("Welcome to Payload Pursuit!");

        // two different usernames
        Player player1 = loadPlayer(getUserName(""));
        Player player2 = loadPlayer(getUserName(player1.getName()));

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

        // record the result - both played, lowest score wins
        player1.addMatch();
        player2.addMatch();
        if (firstScore < secondScore) {
            first.addWin();
        } else if (secondScore < firstScore) {
            second.addWin();
        }
        return true;
    }

    // one player vs the computer - full match
    public boolean playVsBot() {
        // can't be called Computer
        Player player = loadPlayer(getUserName("Computer"));
        // new bot each match, not saved
        Player bot = new Player("Computer", true);
        return playMatch(player, bot);
    }

    // Level 3 - two players, multiple rounds
    public boolean multiRound() {
        Player player1 = loadPlayer(getUserName(""));
        Player player2 = loadPlayer(getUserName(player1.getName()));
        return playMatch(player1, player2);
    }

    // plays a full match between any two players
    private boolean playMatch(Player player1, Player player2) {

        // random first player
        Player first = player1;
        Player second = player2;
        if (random.nextBoolean()) {
            first = player2;
            second = player1;
        }

        // target and scores
        int target = RuleConfig.getInitialTarget();
        int player1TotalScore = 0;
        int player2TotalScore = 0;

        // play every round
        for (int round = 1; round <= RuleConfig.getRounds(); round++) {
            // fresh deck every round
            deck.shuffle();

            // round info
            System.out.println("\n-- Round " + round + " -- \nTarget: " + target);
            System.out.println(first.getName() + " plays first!");

            // both players play their turn
            int firstCurScore = playTurn(first, target);
            int secondCurScore = playTurn(second, target);

            // add each round score to the right player's total
            if (first == player1) {
                player1TotalScore += firstCurScore;
                player2TotalScore += secondCurScore;
            } else {
                player1TotalScore += secondCurScore;
                player2TotalScore += firstCurScore;
            }

            // round winner and total scores
            displayRoundWinner(first, firstCurScore, second, secondCurScore);
            System.out.println();
            System.out.println("-- Total Scores -- \n" + player1.getName() + ": " + player1TotalScore + "\n " + player2.getName() + ": " + player2TotalScore);
            pause(pauseTime);

            // new target and new first player for next round
            target = moveTarget(target, first, second);
            Player tempPlayer = first;
            first = second;
            second = tempPlayer;
        } // end loop

        // match winner calculation
        pause(pauseTime);
        System.out.println("\n--- Match Over ---");

        // both players played a match
        player1.addMatch();
        player2.addMatch();

        Player winner;
        if (player1TotalScore < player2TotalScore) {
            winner = player1;

        }
        else if (player2TotalScore < player1TotalScore) {
            winner = player2;

        }
        else {
            System.out.println("The match is a draw!");
            System.out.println("-- Final Scores --\n " + player1.getName() + ": " + player1TotalScore + "\n " + player2.getName() + ": " + player2TotalScore);
            return true;
        }

        winner.addWin();

        // display match winner
        System.out.println("The match winner is: " + winner.getName() + "!");
        System.out.println("-- Final Scores --\n " + player1.getName() + ": " + player1TotalScore + "\n " + player2.getName() + ": " + player2TotalScore);

        return true;




    }

    // get a valid username from the user
    private String getUserName(String pTakenName) {
        System.out.println("Enter your Username:");
        String userName = input.nextLine().trim();
        while (!Player.userNameVerify(userName) || userName.equalsIgnoreCase(pTakenName)) {
            System.out.println("Invalid username. Please enter a different username.");
            userName = input.nextLine().trim();
        }
        return userName;
    }

    // gives the best result for player when they get an ace
    int getAceValue(Player pPlayer, int pTarget) {
        // aces are 11 by default
        // get players hand total and score
        int bestTotal = pPlayer.getHandTotal();
        int bestScore = calcScore(bestTotal, pTarget);

        // check if changing aces to 1 gives a better score for each ace
        for (int i = 1; i <= pPlayer.getNumAces(); i++) {
            int newTotal = pPlayer.getHandTotal() - (10 * i);
            int newScore = calcScore(newTotal, pTarget);
            // is its better it is changed
            if (newScore < bestScore) {
                bestTotal = newTotal;
                bestScore = newScore;
            }
        }
        return bestTotal;
    }

    // general rules
    public boolean displayRules() {
        System.out.println("The rules are as follows:");
        System.out.println("To win get as close to the target as possible.");
        System.out.println("Cards are ranked by values e.g. Q♥ = 10 -- 5♣ = 5");
        System.out.println("Aces can be 1 or 11, whichever is best for you.");
        System.out.println("If you overshoot the target, your additional points are multiplied by " + RuleConfig.getOvershootMultiplier() + ".");
        System.out.println("If you hit the target exactly, you get a bonus of " + RuleConfig.getPerfectHitBonus() + " points.");
        System.out.println("For example if the target is 50.... \n value of 60 = " + (RuleConfig.getOvershootMultiplier() * 10) + " points \n value of 40 = 10 points \n value of 50 = " + RuleConfig.getPerfectHitBonus() + " points");
        System.out.println("--Lowest score wins!--");
        return true;
    }

    // lowest score wins the round - false if it's a draw
    private boolean displayRoundWinner(Player pFirst, int pFirstScore, Player pSecond, int pSecondScore) {
        if (pFirstScore < pSecondScore) {
            System.out.println(pFirst.getName() + " wins the round!");
        } else if (pSecondScore < pFirstScore) {
            System.out.println(pSecond.getName() + " wins the round!");
        } else {
            System.out.println("It's a draw!");
            return false;
        }
        return true;
    }

    // moves target based on player scores
    int moveTarget(int pTarget, Player pFirst, Player pSecond) {
        int firstHand = getAceValue(pFirst, pTarget);
        int secondHand = getAceValue(pSecond, pTarget);

        // if both players undershoot, target goes up by 4
        if (firstHand < pTarget && secondHand < pTarget) {
            return pTarget + RuleConfig.getShiftTargetUp();

            // if both players overshoot, target goes down by 4
        } else if (firstHand > pTarget && secondHand > pTarget) {
            return pTarget - RuleConfig.getShiftTargetDown();
        }
        return pTarget;
    }

    // the bot picks how many cards to draw
    int getBotGuess(String pName) {
        int guess;

        if (deck.getCardsLeft() == RuleConfig.getDeckSize()) {
            // bot goes first - random number between min and max (2-6)
            guess = random.nextInt(RuleConfig.getBotGuessMax() - RuleConfig.getBotGuessMin() + 1)
                    + RuleConfig.getBotGuessMin();
        } else {
            // bot goes second - first player's guess + 2
            guess = lastGuess + RuleConfig.getBotSecondOffset();
        }

        // never more than the cards left
        if (guess > deck.getCardsLeft()) {
            guess = deck.getCardsLeft();
        }

        if (!simulating) {
            System.out.println(pName + " draws " + guess + " cards");
        }
        return guess;
    }

    // waits a moment so the output is easier to follow - false if it didn't wait
    private boolean pause(int pTime) {
        if (simulating) {
            // no waiting during a simulation
            return false;
        }
        try {
            Thread.sleep(pTime);
            return true;
        } catch (InterruptedException e) {
            // interrupted - just carry on without waiting
            return false;
        }
    }

    // Level 6 - bots play each other, results shown but not saved
    public boolean runSimulation(int pMatches) {
        simulating = true;

        // make the bots - BotPlayer1 to BotPlayer10
        Player[] bots = new Player[RuleConfig.getNumBots()];
        for (int i = 0; i < bots.length; i++) {
            bots[i] = new Player("BotPlayer" + (i + 1), true);
        }

        // play each match between two different random bots
        int draws = 0;
        for (int match = 1; match <= pMatches; match++) {
            int index1 = random.nextInt(bots.length);
            int index2 = random.nextInt(bots.length);
            while (index2 == index1) {
                // must be a different bot
                index2 = random.nextInt(bots.length);
            }
            if (!simulateMatch(match, bots[index1], bots[index2])) {
                draws++;
            }
        }

        // summary - a separate leaderboard just for this simulation, never saved
        Leaderboard simResults = new Leaderboard();
        for (int i = 0; i < bots.length; i++) {
            if (bots[i].getMatchesPlayed() > 0) {
                simResults.addPlayer(bots[i]);
            }
        }
        simResults.displayLeaderboard("Simulation Results (" + pMatches + " matches)");
        System.out.println("Draws: " + draws);

        simulating = false;
        return true;
    }

    // one simulated match with a round-by-round table - false if it's a draw
    private boolean simulateMatch(int pMatchNum, Player player1, Player player2) {
        System.out.println("\n-- Match " + pMatchNum + " -- " + player1.getName() + " vs " + player2.getName());
        System.out.printf("%-7s%-14s%-7s%-7s%-6s%s%n", "Round", "Name", "Cards", "Score", "Ace", "Result");

        // random first player
        Player first = player1;
        Player second = player2;
        if (random.nextBoolean()) {
            first = player2;
            second = player1;
        }

        int target = RuleConfig.getInitialTarget();
        int player1TotalScore = 0;
        int player2TotalScore = 0;

        for (int round = 1; round <= RuleConfig.getRounds(); round++) {
            deck.shuffle();
            int firstScore = simulateTurn(first, target);
            int secondScore = simulateTurn(second, target);

            // one line per bot
            displaySimRow(round, first, firstScore, secondScore, target);
            displaySimRow(round, second, secondScore, firstScore, target);

            // add each round score to the right player's total
            if (first == player1) {
                player1TotalScore += firstScore;
                player2TotalScore += secondScore;
            } else {
                player1TotalScore += secondScore;
                player2TotalScore += firstScore;
            }

            target = moveTarget(target, first, second);
            Player tempPlayer = first;
            first = second;
            second = tempPlayer;
        }

        player1.addMatch();
        player2.addMatch();

        // match result
        System.out.println("Totals: " + player1.getName() + " " + player1TotalScore + ", " + player2.getName() + " " + player2TotalScore);
        if (player1TotalScore < player2TotalScore) {
            player1.addWin();
            System.out.println("Winner: " + player1.getName());
        } else if (player2TotalScore < player1TotalScore) {
            player2.addWin();
            System.out.println("Winner: " + player2.getName());
        } else {
            System.out.println("Draw");
            return false;
        }
        return true;
    }

    // a bot's turn with no printing - returns the score
    private int simulateTurn(Player pBot, int pTarget) {
        pBot.clearHand();
        int guess = getBotGuess(pBot.getName());
        lastGuess = guess;
        for (int i = 0; i < guess; i++) {
            pBot.addCard(deck.dealCard());
        }
        return calcScore(getAceValue(pBot, pTarget), pTarget);
    }

    // one row of the simulation table
    private boolean displaySimRow(int pRound, Player pBot, int pScore, int pOtherScore, int pTarget) {
        String strAce = "No";
        if (getAceValue(pBot, pTarget) != pBot.getHandTotal()) {
            strAce = "Yes";
        }
        String strResult = "Draw";
        if (pScore < pOtherScore) {
            strResult = "Won";
        } else if (pScore > pOtherScore) {
            strResult = "Lost";
        }
        System.out.printf("%-7d%-14s%-7d%-7d%-6s%s%n", pRound, pBot.getName(), pBot.getNumCards(), pScore, strAce, strResult);
        return true;
    }

} // end class