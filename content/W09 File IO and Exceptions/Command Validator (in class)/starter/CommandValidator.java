import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * CSC260 Spring 2027 — Week 9 In-Class: The Command Validator
 * A scripted run of Niflheim is a file of commands, one per line. Check every command.
 *
 * Name: ____________________
 *
 * Complete each part after the matching lecture section. Messages must match the handout exactly.
 * main (given) runs every part.
 */
public class CommandValidator {
    public static final int PACK_SLOTS = 8;
    public static final int MAX_GOLD = 1000;

    // ---------------- Part 1: detecting problems (throw) ----------------

    /** Throws IllegalArgumentException("Unknown direction: up") unless dir is n, s, e, or w (any capitalization). */
    public static void validateDirection(String dir) {
        // TODO
    }

    /** Throws IllegalArgumentException("Slot must be 1-8, not 12") unless 1 <= slot <= PACK_SLOTS. */
    public static void validateSlot(int slot) {
        // TODO
    }

    /** Throws IllegalArgumentException("Gold must be 1-1000, not 0") unless 1 <= gold <= MAX_GOLD. */
    public static void validateGold(int gold) {
        // TODO
    }

    // ---------------- Part 2: handling problems (try / catch) ----------------

    /**
     * Checks one command: "move n", "take 3", or "pay 25".
     * Returns the gold it pays (0 for move and take), or -1 after printing "Invalid: <reason>".
     */
    public static int parseCommand(String line) {
        // TODO
        return -1;
    }

    // ---------------- Part 3: passing problems up (throws) and cleanup (finally) ----------------

    /** Opens a script file. Doesn't catch FileNotFoundException: the caller decides. */
    public static Scanner openScript(String filename) throws FileNotFoundException {
        // TODO
        return null;
    }

    /** The number of lines in a script, or -1 after printing "Could not open: <file>". Always prints "Script closed." */
    public static int countLines(String filename) {
        // TODO
        return -1;
    }

    // ---------------- Part 4: putting it together (try-with-resources) ----------------

    /** Checks every line of a script and prints how many were valid, invalid, and the gold paid. */
    public static void processScript(String filename) {
        // TODO
    }

    // ---------------- given ----------------

    public static void createScriptFile() throws FileNotFoundException {
        try (PrintWriter out = new PrintWriter("script.txt")) {
            out.println("move n");
            out.println("take 3");
            out.println("pay 25");
            out.println("move up");
            out.println("take 12");
            out.println("pay lots");
            out.println("pay 20");
            out.println("dance");
        }
    }

    public static void main(String[] args) throws FileNotFoundException {
        System.out.println("==== Part 1 ====");
        validateDirection("N");
        validateSlot(8);
        validateGold(1000);
        System.out.println("Good values passed.");
        try { validateDirection("up"); System.out.println("No exception!"); }
        catch (IllegalArgumentException e) { System.out.println("Caught: " + e.getMessage()); }
        try { validateSlot(0); System.out.println("No exception!"); }
        catch (IllegalArgumentException e) { System.out.println("Caught: " + e.getMessage()); }
        try { validateGold(1001); System.out.println("No exception!"); }
        catch (IllegalArgumentException e) { System.out.println("Caught: " + e.getMessage()); }

        System.out.println("==== Part 2 ====");
        System.out.println("pay 25 -> " + parseCommand("pay 25"));
        System.out.println("move w -> " + parseCommand("move w"));
        System.out.println("take nine -> " + parseCommand("take nine"));
        System.out.println("fly n -> " + parseCommand("fly n"));
        System.out.println("pay -> " + parseCommand("pay"));

        System.out.println("==== Part 3 ====");
        createScriptFile();
        System.out.println("script.txt -> " + countLines("script.txt"));
        System.out.println("lost.txt -> " + countLines("lost.txt"));

        System.out.println("==== Part 4 ====");
        processScript("script.txt");
        processScript("lost.txt");
    }
}
