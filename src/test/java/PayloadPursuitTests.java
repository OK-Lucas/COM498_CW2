import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

// Tests for Payload Pursuit - scoring, Aces, target shift, leaderboard, players, cards, deck, stack, config, bot

public class PayloadPursuitTests {
    // All test must pass ZOMBIES
    // Z - zero/null values
    // O - one value
    // M - many values
    // B - boundary (min/max)
    // I - interface (does it do what it's supposed to)
    // E - exception Handling
    // S - Scenarios (Happy scenario / unhappy scenario / edge cases )



    // loads new game
    private PayloadPursuit game = new PayloadPursuit();

    // make a custom player
    private Player makePlayer(String... pRanks) {
        Player player = new Player("Test");
        for (int i = 0; i < pRanks.length; i++) {
            player.addCard(new Card(pRanks[i], "♠"));
        }
        return player;
    }

    // make a leaderboard holding players with the given wins (names A, B, C...)
    private Leaderboard makeLeaderboard(int... pWins) {
        Leaderboard leaderboard = new Leaderboard();
        for (int i = 0; i < pWins.length; i++) {
            String strName = "" + (char) ('A' + i);
            leaderboard.addPlayer(new Player(strName, pWins[i], pWins[i]));
        }
        return leaderboard;
    }

    // run a display method and return what it printed
    private String captureOutput(Runnable pAction) {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        pAction.run();
        System.setOut(original);
        return output.toString();
    }

    // --- Scoring ---
    // Z - empty hand scores the full gap to the target
    @Test
    void scoreZeroTotal() {
        assertEquals(36, game.calcScore(0, 36));
    }

    // I - undershoot: target - total
    @Test
    void scoreUnderTarget() {
        assertEquals(6, game.calcScore(30, 36));
    }

    // I - overshoot: 2 x (total - target)
    @Test
    void scoreOverTarget() {
        assertEquals(8, game.calcScore(40, 36));
    }

    // B - one under the target
    @Test
    void scoreOneUnder() {
        assertEquals(1, game.calcScore(35, 36));
    }

    // B - one over the target (doubled)
    @Test
    void scoreOneOver() {
        assertEquals(2, game.calcScore(37, 36));
    }

    // M - a full deck drawn (380) - large overshoot
    @Test
    void scoreFullDeck() {
        assertEquals(688, game.calcScore(380, 36));
    }

    // S - perfect hit gives the bonus
    @Test
    void scorePerfectHit() {
        assertEquals(-4, game.calcScore(36, 36));
    }





    // --- Ace optimisation ---
    // Z - no Aces: total unchanged
    @Test
    void aceNoAces() {
        assertEquals(20, game.getAceValue(makePlayer("K", "Q"), 36));
    }

    // O - one Ace stays 11 (35 scores 1, 25 would score 11)
    @Test
    void aceStaysEleven() {
        assertEquals(35, game.getAceValue(makePlayer("A", "9", "10", "5"), 36));
    }

    // O - one Ace drops to 1 (54 over -> 44 perfect hit)
    @Test
    void aceDropsToOne() {
        assertEquals(44, game.getAceValue(makePlayer("10", "J", "A", "9", "5", "9"), 44));
    }

    // B - already a perfect hit with Ace as 11, so it stays
    @Test
    void aceAlreadyPerfect() {
        assertEquals(36, game.getAceValue(makePlayer("A", "10", "10", "5"), 36));
    }

    // M - two Aces, both drop (57 -> 37)
    @Test
    void aceTwoBothDrop() {
        assertEquals(37, game.getAceValue(makePlayer("A", "A", "K", "Q", "9", "6"), 36));
    }

    // M - two Aces mixed: one 11, one 1 (31 -> 21 perfect)
    @Test
    void aceTwoMixed() {
        assertEquals(21, game.getAceValue(makePlayer("A", "A", "9"), 21));
    }

    // M - three Aces: best is two dropped (53 -> 33)
    @Test
    void aceThreeAces() {
        assertEquals(33, game.getAceValue(makePlayer("A", "A", "A", "K", "K"), 36));
    }

    // S - hand of only Aces (44 -> 34)
    @Test
    void aceAllAces() {
        assertEquals(34, game.getAceValue(makePlayer("A", "A", "A", "A"), 36));
    }




    // --- Target shift ---
    // S - both players under -> target goes up 4
    @Test
    void targetBothUnder() {
        assertEquals(40, game.moveTarget(36, makePlayer("K", "K", "J"), makePlayer("K", "K", "8")));
    }

    // S - both players over -> target goes down 4
    @Test
    void targetBothOver() {
        assertEquals(32, game.moveTarget(36, makePlayer("K", "K", "K", "J"), makePlayer("K", "K", "K", "8")));
    }

    // S - one under, one over -> no change
    @Test
    void targetSplit() {
        assertEquals(36, game.moveTarget(36, makePlayer("K", "K", "J"), makePlayer("K", "K", "K", "J")));
    }

    // S - perfect hit + under -> no change
    @Test
    void targetPerfectAndUnder() {
        assertEquals(36, game.moveTarget(36, makePlayer("K", "K", "K", "6"), makePlayer("K", "K", "J")));
    }

    // S - both perfect hits -> no change
    @Test
    void targetBothPerfect() {
        assertEquals(36, game.moveTarget(36, makePlayer("K", "K", "K", "6"), makePlayer("K", "K", "K", "6")));
    }

    // B - both one under (35) -> still counts as both under
    @Test
    void targetBothOneUnder() {
        assertEquals(40, game.moveTarget(36, makePlayer("K", "K", "K", "5"), makePlayer("K", "K", "K", "5")));
    }

    // B - both one over (37) -> still counts as both over
    @Test
    void targetBothOneOver() {
        assertEquals(32, game.moveTarget(36, makePlayer("K", "K", "K", "7"), makePlayer("K", "K", "K", "7")));
    }

    // I - uses the Ace-optimised total: A K K K = 41 over, but Ace as 1 = 31 under
    @Test
    void targetUsesAceTotal() {
        assertEquals(40, game.moveTarget(36, makePlayer("A", "K", "K", "K"), makePlayer("K", "K", "J")));
    }

    // M - works from a target that has already moved (40 -> 44)
    @Test
    void targetAlreadyMoved() {
        assertEquals(44, game.moveTarget(40, makePlayer("K", "K", "J"), makePlayer("K", "K", "8")));
    }



    // --- Leaderboard (own sort + own search) ---
    // I - insertion sort puts most wins first (1, 4, 2 -> 4, 2, 1)
    @Test
    void rankMostWinsFirst() {
        Leaderboard leaderboard = makeLeaderboard(1, 4, 2);
        leaderboard.rankPlayers();
        assertEquals("B", leaderboard.getPlayer(0).getName());
        assertEquals("C", leaderboard.getPlayer(1).getName());
        assertEquals("A", leaderboard.getPlayer(2).getName());
    }

    // S - equal wins keep their order (insertion sort is stable)
    @Test
    void rankIsStable() {
        Leaderboard leaderboard = makeLeaderboard(2, 3, 2);
        leaderboard.rankPlayers();
        assertEquals("B", leaderboard.getPlayer(0).getName());
        assertEquals("A", leaderboard.getPlayer(1).getName());
        assertEquals("C", leaderboard.getPlayer(2).getName());
    }

    // I - search ignores upper/lower case
    @Test
    void searchIgnoresCase() {
        Leaderboard leaderboard = new Leaderboard();
        leaderboard.addPlayer(new Player("Lucas"));
        assertEquals("Lucas", leaderboard.searchPlayer("LUCAS").getName());
    }

    // Z - searching an empty leaderboard returns null
    @Test
    void searchEmptyLeaderboard() {
        assertNull(new Leaderboard().searchPlayer("Lucas"));
    }

    // S - searching for a name that isn't there returns null
    @Test
    void searchNotFound() {
        assertNull(makeLeaderboard(1, 2).searchPlayer("Nobody"));
    }

    // E - adding null is rejected
    @Test
    void addNullPlayer() {
        assertFalse(new Leaderboard().addPlayer(null));
    }

    // B - the leaderboard is full at the max players, so one more is rejected
    @Test
    void leaderboardFull() {
        Leaderboard leaderboard = new Leaderboard();
        for (int i = 0; i < RuleConfig.getMaxPlayers(); i++) {
            assertTrue(leaderboard.addPlayer(new Player("P" + i)));
        }
        assertFalse(leaderboard.addPlayer(new Player("OneTooMany")));
    }

    // I - removing a player shifts the rest down
    @Test
    void removePlayerShifts() {
        Leaderboard leaderboard = makeLeaderboard(1, 2, 3);
        assertTrue(leaderboard.removePlayer("b"));
        assertEquals(2, leaderboard.getNumPlayers());
        assertEquals("C", leaderboard.getPlayer(1).getName());
    }

    // S - removing a name that isn't there returns false
    @Test
    void removePlayerNotFound() {
        assertFalse(makeLeaderboard(1, 2).removePlayer("Nobody"));
    }

    // B - more than x wins is strict: exactly x is NOT listed
    @Test
    void playersAboveIsStrict() {
        Leaderboard leaderboard = makeLeaderboard(2, 3);
        String output = captureOutput(() -> leaderboard.displayPlayersAbove(2));
        assertTrue(output.contains("B - 3 wins"));
        assertFalse(output.contains("A - 2 wins"));
    }

    // Z - nobody above x shows a message instead of an empty list
    @Test
    void playersAboveNone() {
        Leaderboard leaderboard = makeLeaderboard(1, 2);
        String output = captureOutput(() -> leaderboard.displayPlayersAbove(5));
        assertTrue(output.contains("No players have more than 5 wins"));
    }

    // S - compare fails if a player is missing, works if both exist
    @Test
    void comparePlayers() {
        Leaderboard leaderboard = makeLeaderboard(1, 2);
        captureOutput(() -> {
            assertFalse(leaderboard.comparePlayers("A", "Nobody"));
            assertTrue(leaderboard.comparePlayers("A", "B"));
        });
    }



    // --- Player + usernames ---
    // Z - blank name fails
    @Test
    void nameBlank() {
        assertFalse(Player.userNameVerify(""));
    }

    // B - 12 characters passes, 13 fails
    @Test
    void nameLengthBoundary() {
        assertTrue(Player.userNameVerify("abcdefghijkl"));
        assertFalse(Player.userNameVerify("abcdefghijklm"));
    }

    // E - a comma would break the save file, so it fails
    @Test
    void nameWithComma() {
        assertFalse(Player.userNameVerify("lu,cas"));
    }

    // E - adding a null card is rejected
    @Test
    void addNullCard() {
        assertFalse(new Player("Test").addCard(null));
    }

    // I - clearHand empties the hand
    @Test
    void clearHandEmpties() {
        Player player = makePlayer("K", "Q", "A");
        assertTrue(player.clearHand());
        assertEquals(0, player.getNumCards());
        assertEquals(0, player.getHandTotal());
    }

    // Z/O/M - counting Aces: none, one, four
    @Test
    void countAces() {
        assertEquals(0, makePlayer("K", "Q").getNumAces());
        assertEquals(1, makePlayer("A", "Q").getNumAces());
        assertEquals(4, makePlayer("A", "A", "A", "A").getNumAces());
    }

    // Z - no matches played gives 0% (no divide by zero)
    @Test
    void winPercentageNoMatches() {
        assertEquals(0.0, new Player("Test").getWinPercentage(), 0.001);
    }

    // I - 1 win from 3 matches is 33.3%
    @Test
    void winPercentage() {
        assertEquals(33.333, new Player("Test", 1, 3).getWinPercentage(), 0.001);
    }



    // --- Card values ---
    // I - number cards are worth their number
    @Test
    void cardNumberValues() {
        assertEquals(2, new Card("2", "♠").getValue());
        assertEquals(10, new Card("10", "♠").getValue());
    }

    // I - J, Q, K are 10 and an Ace starts at 11
    @Test
    void cardPictureAndAceValues() {
        assertEquals(10, new Card("J", "♠").getValue());
        assertEquals(10, new Card("Q", "♠").getValue());
        assertEquals(10, new Card("K", "♠").getValue());
        assertEquals(11, new Card("A", "♠").getValue());
    }

    // I - only an Ace is an Ace, and cards print as rank + suit
    @Test
    void cardAceAndDisplay() {
        assertTrue(new Card("A", "♥").getIsAce());
        assertFalse(new Card("K", "♥").getIsAce());
        assertEquals("Q♥", new Card("Q", "♥").toString());
    }


    // --- Deck + LinkedStack ---
    // I - a new deck has 52 cards
    @Test
    void deckStartsFull() {
        assertEquals(52, new Deck().getCardsLeft());
    }

    // M - dealing the whole deck gives 380 total and 4 Aces
    @Test
    void deckContents() {
        Deck deck = new Deck();
        int total = 0;
        int aces = 0;
        for (int i = 0; i < 52; i++) {
            Card card = deck.dealCard();
            total += card.getValue();
            if (card.getIsAce()) {
                aces++;
            }
        }
        assertEquals(380, total);
        assertEquals(4, aces);
    }

    // Z/E - dealing from an empty deck returns null
    @Test
    void dealFromEmptyDeck() {
        Deck deck = new Deck();
        for (int i = 0; i < 52; i++) {
            deck.dealCard();
        }
        assertNull(deck.dealCard());
    }

    // I - shuffle refills the deck to 52
    @Test
    void shuffleRefills() {
        Deck deck = new Deck();
        for (int i = 0; i < 10; i++) {
            deck.dealCard();
        }
        assertEquals(42, deck.getCardsLeft());
        assertTrue(deck.shuffle());
        assertEquals(52, deck.getCardsLeft());
    }

    // I - the stack is last in, first out
    @Test
    void stackLastInFirstOut() {
        LinkedStack<String> stack = new LinkedStack<>();
        stack.push("A");
        stack.push("B");
        assertEquals(2, stack.size());
        assertEquals("B", stack.peek());
        assertEquals("B", stack.pop());
        assertEquals("A", stack.pop());
        assertTrue(stack.isEmpty());
    }

    // Z/E - pop and peek on an empty stack return null
    @Test
    void emptyStack() {
        LinkedStack<String> stack = new LinkedStack<>();
        assertNull(stack.pop());
        assertNull(stack.peek());
        assertEquals(0, stack.size());
    }



    // --- RuleConfig (Variant C) ---
    // I - every Variant C value comes from RuleConfig
    @Test
    void variantCValues() {
        assertEquals("C", RuleConfig.getVariant());
        assertEquals(5, RuleConfig.getRounds());
        assertEquals(36, RuleConfig.getInitialTarget());
        assertEquals(2, RuleConfig.getOvershootMultiplier());
        assertEquals(-4, RuleConfig.getPerfectHitBonus());
        assertEquals(4, RuleConfig.getShiftTargetUp());
        assertEquals(4, RuleConfig.getShiftTargetDown());
        assertEquals(2, RuleConfig.getBotGuessMin());
        assertEquals(6, RuleConfig.getBotGuessMax());
        assertEquals(2, RuleConfig.getBotSecondOffset());
    }



    // --- Bot rules ---
    // B - a bot going first always guesses between 2 and 6
    @Test
    void botFirstGuessInRange() {
        captureOutput(() -> {
            for (int i = 0; i < 100; i++) {
                int guess = game.getBotGuess("Bot");
                assertTrue(guess >= RuleConfig.getBotGuessMin() && guess <= RuleConfig.getBotGuessMax());
            }
        });
    }

    // --- Newer checks (reserved names, compare, titles) ---

    // E - names the bots use are reserved, but similar names are fine
    @Test
    void nameReserved() {
        assertFalse(Player.userNameVerify("Computer"));
        assertFalse(Player.userNameVerify("computer"));
        assertFalse(Player.userNameVerify("BotPlayer1"));
        assertFalse(Player.userNameVerify("botplayer99"));
        assertTrue(Player.userNameVerify("Bot"));
        assertTrue(Player.userNameVerify("Comp"));
    }

    // S - comparing a player with themselves is rejected
    @Test
    void compareSamePlayer() {
        Leaderboard leaderboard = makeLeaderboard(1, 2);
        captureOutput(() -> assertFalse(leaderboard.comparePlayers("A", "a")));
    }

    // I - a custom title is used instead of "Leaderboard"
    @Test
    void leaderboardCustomTitle() {
        Leaderboard leaderboard = makeLeaderboard(1);
        String output = captureOutput(() -> leaderboard.displayLeaderboard("Simulation Results"));
        assertTrue(output.contains("--- Simulation Results ---"));
        assertFalse(output.contains("--- Leaderboard ---"));
    }

} // end class