import java.util.Scanner;
public class PayloadPursuit {

    // IVC
    private Deck deck;
    private Scanner input;

    // constructor
    public PayloadPursuit() {
        deck = new Deck();
        input = new Scanner(System.in);
    }

    public boolean playSingleRound() {

        return true; // placeholder return value
    }

    private int getGuessFromPlayer() {
        int guess = 0;
        System.out.print("Enter your guess: ");
        guess = input.nextInt();
        return guess;
    }

    private int calcScore() {
        return 0;
    }

} // end class
