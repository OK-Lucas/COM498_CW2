import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests for Level 3.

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



} // end class