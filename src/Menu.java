import java.util.NoSuchElementException;
import java.util.Scanner;

public class Menu {

    // IVC
    private Scanner input;
    private Leaderboard leaderboard;
    private PayloadPursuit game;

    // constructor
    public Menu() {
        input = new Scanner(System.in);
        leaderboard = new Leaderboard();
        game = new PayloadPursuit(input, leaderboard);
        // bring back saved players
        leaderboard.loadFromFile();
    } // end Menu

    // main menu - loops until the user picks Exit
    public boolean runMenu() {
        System.out.println("--- Payload Pursuit! ---");

        // main menu loop - if the input ever closes, save and exit instead of crashing
        int choice = 0;
        try {
            while (choice != 9) {
                displayOptions();
                choice = getNumber("Choose an option (1-9):", 1, 9);

                // play a match
                if (choice == 1) {
                    playMatchMenu();
                    // save after every game
                    leaderboard.saveToFile();

                    // display the leaderboard
                } else if (choice == 2) {
                    leaderboard.displayLeaderboard();

                    // run a simulation
                } else if (choice == 3) {
                    int matches = getNumber("How many matches to simulate? (1-100)", 1, 100);
                    game.runSimulation(matches);

                    // compare two players
                } else if (choice == 4) {
                    System.out.println("Enter the first player's name:");
                    String strName1 = input.nextLine().trim();
                    System.out.println("Enter the second player's name:");
                    String strName2 = input.nextLine().trim();
                    leaderboard.comparePlayers(strName1, strName2);

                    // search for a player
                } else if (choice == 5) {
                    System.out.println("Enter the player's name:");
                    leaderboard.displayPlayer(input.nextLine().trim());

                    // display players with more than x wins
                } else if (choice == 6) {
                    int wins = getNumber("Show players with more than how many wins?", 0, 1000);
                    leaderboard.displayPlayersAbove(wins);

                    // remove a player
                } else if (choice == 7) {
                    System.out.println("Enter the player's name to remove:");
                    String strName = input.nextLine().trim();
                    Player player = leaderboard.searchPlayer(strName);
                    if (player != null && leaderboard.removePlayer(strName)) {
                        leaderboard.saveToFile();
                        System.out.println(player.getName() + " removed");
                    } else {
                        System.out.println("No player called " + strName + " found");
                    }

                    // show the rules
                } else if (choice == 8) {
                    game.displayRules();
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }
        // exit
        leaderboard.saveToFile();
        System.out.println("Exiting the game...");
        return true;
    }

    // print the menu options
    private boolean displayOptions() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Play Match");
        System.out.println("2. View Leaderboard");
        System.out.println("3. Run a Simulation");
        System.out.println("4. Compare Two Players");
        System.out.println("5. Search Player History");
        System.out.println("6. List Players with > x Match Wins");
        System.out.println("7. Remove Player");
        System.out.println("8. View Rules");
        System.out.println("9. Exit");
        return true;
    }

    // ask for a whole number between min and max
    private int getNumber(String pPrompt, int pMin, int pMax) {
        int number = 0;
        boolean valid = false;
        // loop until a valid number is entered
        while (!valid) {
            System.out.println(pPrompt);
            if (input.hasNextInt()) {
                number = input.nextInt();
                if (number >= pMin && number <= pMax) {
                    valid = true;
                } else {
                    System.out.println("Please enter a number between " + pMin + " and " + pMax);
                }
            } else {
                System.out.println("That's not a valid number, try again");
            }

            // clears line
            input.nextLine();
        }
        return number;
    }

    // sub-menu for option 1 - pick a game mode - false if the user goes back
    private boolean playMatchMenu() {
        System.out.println("\n--- Match Options ---");
        System.out.println("1. One player - single round");
        System.out.println("2. One player - vs bot");
        System.out.println("3. Two player - single round");
        System.out.println("4. Two player - " + RuleConfig.getRounds() + " round");
        System.out.println("5. Back");
        int choice = getNumber("Choose a mode (1-5):", 1, 5);

        if (choice == 1) {
            return game.playSingleRound();
        } else if (choice == 2) {
            return game.playVsBot();
        } else if (choice == 3) {
            return game.playTwoPlayer();
        } else if (choice == 4) {
            return game.multiRound();
        }
        // 5 - back to the main menu
        return false;
    }

} // end class