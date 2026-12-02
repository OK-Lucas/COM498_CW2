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

    // I - perfect hit gives the bonus
    @Test
    void scorePerfectHit() {
        assertEquals(-4, game.calcScore(36, 36));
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

    // --- Ace optimisation ---
    // TODO - no Aces, Ace stays 11, Ace drops to 1, two Aces

    // --- Target shift ---
    // TODO - both under, both over, split, perfect hit



} // end class