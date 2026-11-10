public class RuleConfig {

    // Based on my B number
    public static final String VARIANT = "C";

    // Match structure
    public static final int ROUNDS_PER_MATCH = 5;
    public static final int INITIAL_TARGET = 36;

    // Scoring
    public static final int OVERSHOOT_MULTIPLIER = 2;
    public static final int PERFECT_HIT_BONUS = -4;

    // Target adjustment after each round
    public static final int TARGET_SHIFT_BOTH_UNDER = 4;   // target += this
    public static final int TARGET_SHIFT_BOTH_OVER = 4;    // target -= this

    // Simulation mode
    public static final int SIM_FIRST_GUESS_MIN = 2;
    public static final int SIM_FIRST_GUESS_MAX = 6;
    public static final int SIM_SECOND_PLAYER_OFFSET = 2;

    // Deck
    public static final int DECK_SIZE = 52;

        



} // end class
