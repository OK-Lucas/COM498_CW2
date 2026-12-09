public class RuleConfig {
    // Rules (IVC)
    private static final int deckSize = 52;
    private static final int maxHand = 26;
    private static final String variant = "C";
    private static final int rounds = 5;
    private static final int initialTarget = 36;
    private static final int overshootMultiplier = 2;
    private static final int perfectHitBonus = -4;
    private static final int maxUserName = 12;
    private static final int shiftTargetUp = 4;
    private static final int shiftTargetDown = 4;
    private static final int maxPlayers = 100;
    private static final int botGuessMin = 2;
    private static final int botGuessMax = 6;
    private static final int botSecondOffset = 2;
    private static final int numBots = 10;
    private static final String saveFile = "players.txt";


    //getter methods
    public static int getDeckSize() {
        return deckSize;
    }

    public static int getMaxHand() {
        return maxHand;
    }

    public static String getVariant() {
        return variant;
    }

    public static int getRounds() {
        return rounds;
    }

    public static int getInitialTarget() {
        return initialTarget;
    }

    public static int getOvershootMultiplier() {
        return overshootMultiplier;
    }

    public static int getPerfectHitBonus() {
        return perfectHitBonus;
    }

    public static int getMaxUserName() {
        return maxUserName;
    }

    public static int getShiftTargetUp() {
        return shiftTargetUp;
    }

    public static int getShiftTargetDown() {
        return shiftTargetDown;
    }

    public static int getMaxPlayers() {
        return maxPlayers;
    }

    public static int getBotGuessMin() {
        return botGuessMin;
    }

    public static int getBotGuessMax() {
        return botGuessMax;
    }

    public static int getBotSecondOffset() {
        return botSecondOffset;
    }

    public static int getNumBots() {
        return numBots;
    }

    public static String getSaveFile() {
        return saveFile;
    }



    // end getter methods

} // end class