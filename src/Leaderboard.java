import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Leaderboard {

    // IVC
    private Player[] players;
    private int numPlayers;

    // constructor
    public Leaderboard() {
        players = new Player[RuleConfig.getMaxPlayers()];
        numPlayers = 0;
    }


    // add a new player - false if the leaderboard is full
    public boolean addPlayer(Player pPlayer) {
        // no player given or leaderboard is full it returns false
        if (pPlayer == null || numPlayers >= players.length) {
            return false;
        }
        players[numPlayers] = pPlayer;
        numPlayers++;
        return true;
    }

    // position of a player by name - -1 if not found
    private int findIndex(String pName) {
        boolean found = false;
        int index = 0;

        // search for the player
        while (!found && index < numPlayers) {
            if (players[index].getName().equalsIgnoreCase(pName)) {
                found = true;
            } else {
                index++;
            }
        }

        // return the index if found, -1 if not
        if (found) {
            return index;
        }
        return -1;
    }

    // find a player by name
    public Player searchPlayer(String pName) {
        int index = findIndex(pName);
        if (index == -1) {
            return null;
        }
        return players[index];
    }

    // remove a player by name - false if not found
    public boolean removePlayer(String pName) {
        // search for a player
        int index = findIndex(pName);
        if (index == -1) {
            // player not found
            return false;
        }

        // shift everyone after them one place left
        for (int i = index; i < numPlayers - 1; i++) {
            players[i] = players[i + 1];
        }

        // clear the old last slot
        players[numPlayers - 1] = null;
        numPlayers--;
        return true;
    }

    // sort players by wins,
    public boolean rankPlayers() {

        for (int i = 1; i < numPlayers; i++) {
            Player curPlayer = players[i];
            int index = i - 1;

            // move players
            while (index >= 0 && players[index].getWins() < curPlayer.getWins()) {
                players[index + 1] = players[index];
                index--;
            }
            // drop into the gap
            players[index + 1] = curPlayer;
        }

        return true;
    }

    // print every player with their wins, most first - false if there's no one to show
    public boolean displayLeaderboard() {
        return displayLeaderboard("Leaderboard");
    }

    // same as above with a custom title (used by the simulation results)
    public boolean displayLeaderboard(String pTitle) {

        // no players to display
        if (numPlayers == 0) {
            System.out.println("No Saved Players");
            return false;
        }

        // sort players by wins
        rankPlayers();

        // display leaderboard
        System.out.println("\n--- " + pTitle + " ---");
        System.out.printf("%-6s%-14s%s%n", "Rank", "Name", "Wins");
        for (int i = 0; i < numPlayers; i++) {
            System.out.printf("%-6d%-14s%d%n", i + 1, players[i].getName(), players[i].getWins());
        }
        return true;
    }

    // print players with more than x wins - false if nobody qualifies
    public boolean displayPlayersAbove(int pWins) {

        rankPlayers();
        boolean anyFound = false;

        // display players
        System.out.println("\n--- Players with more than " + pWins + " wins ---");
        for (int i = 0; i < numPlayers; i++) {
            if (players[i].getWins() > pWins) {
                System.out.println(players[i].getName() + " - " + players[i].getWins() + " wins");
                anyFound = true;
            }
        }

        // no players
        if (!anyFound) {
            System.out.println("No players have more than " + pWins + " wins");
        }
        return anyFound;
    }

    // head-to-head stats for two players - false if either isn't found
    public boolean comparePlayers(String pName1, String pName2) {
        Player player1 = searchPlayer(pName1);
        Player player2 = searchPlayer(pName2);

        // both must exist
        if (player1 == null || player2 == null) {
            System.out.println("One or more players not found");
            return false;
        }
        // must be two different players
        if (player1 == player2) {
            System.out.println("Please choose two different players");
            return false;
        }
        // display players
        System.out.println("\n       --- Compare Players ---");
        System.out.printf("%-14s%-10s%-8s%s%n", "Name", "Matches", "Wins", "Win %");
        System.out.printf("%-14s%-10d%-8d%.1f%%%n", player1.getName(), player1.getMatchesPlayed(), player1.getWins(), player1.getWinPercentage());
        System.out.printf("%-14s%-10d%-8d%.1f%%%n", player2.getName(), player2.getMatchesPlayed(), player2.getWins(), player2.getWinPercentage());
        return true;
    }

    // show one player's history - false if not found
    public boolean displayPlayer(String pName) {
        Player player = searchPlayer(pName);
        if (player == null) {
            System.out.println("No player called " + pName + " found");
            return false;
        }

        System.out.println("\n--- " + player.getName() + " ---");
        System.out.println("Matches played: " + player.getMatchesPlayed());
        System.out.println("Wins: " + player.getWins());
        System.out.printf("Win rate: %.1f%%%n", player.getWinPercentage());
        return true;
    }

    // save every player to the text file - one line each: name,wins,matches
    public boolean saveToFile() {
        try {
            PrintWriter writer = new PrintWriter(RuleConfig.getSaveFile());
            for (int i = 0; i < numPlayers; i++) {
                writer.println(players[i].getName() + "," + players[i].getWins() + "," + players[i].getMatchesPlayed());
            }
            writer.close();
            return true;
        } catch (FileNotFoundException e) {
            System.out.println("Could not save players");
            return false;
        }
    }

    // load players from the text file - false if there's no file
    public boolean loadFromFile() {
        File file = new File(RuleConfig.getSaveFile());
        if (!file.exists()) {
            return false;
        }

        try {
            Scanner fileReader = new Scanner(file);
            int skipped = 0;
            while (fileReader.hasNextLine()) {
                String line = fileReader.nextLine().trim();
                String[] parts = line.split(",");

                // skip blank or broken lines
                if (parts.length == 3) {
                    String strName = parts[0].trim();
                    try {
                        int wins = Integer.parseInt(parts[1].trim());
                        int matches = Integer.parseInt(parts[2].trim());

                        // valid name, not a duplicate, and stats that make sense
                        if (Player.userNameVerify(strName) && searchPlayer(strName) == null
                                && wins >= 0 && matches >= 0 && wins <= matches) {
                            if (!addPlayer(new Player(strName, wins, matches))) {
                                // leaderboard is full
                                skipped++;
                            }
                        }
                    } catch (NumberFormatException e) {
                        // not a number - skip this line
                    }
                }
            }
            fileReader.close();

            if (skipped > 0) {
                System.out.println("Leaderboard full - " + skipped + " saved players could not be loaded");
            }
            return true;
        } catch (FileNotFoundException e) {
            return false;
        }
    }

    // getter methods

    public Player getPlayer(int pIndex) {
        // boundary check
        if (pIndex < 0 || pIndex >= numPlayers) {
            return null;
        }
        // return the player
        return players[pIndex];
    }

    public int getNumPlayers() {
        return numPlayers;
    }

    // end getter methods

} // end class