import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests for Level 3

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
    // TODO - under, over, perfect

    // --- Ace optimisation ---
    // TODO - no Aces, Ace stays 11, Ace drops to 1, two Aces

    // --- Target shift ---
    // TODO - both under, both over, split, perfect hit



} // end class