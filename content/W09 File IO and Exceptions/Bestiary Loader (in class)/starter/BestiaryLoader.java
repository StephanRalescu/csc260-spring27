import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * CSC260 Spring 2027 — Week 9 In-Class: The Bestiary Loader
 * Niflheim's enemy list lives in a file. Read it, write it, and report on it.
 *
 * Name: ____________________
 *
 * Complete each part after the matching lecture section. Parts 5 and 6 are independent work.
 * main (given) runs every part; a part you haven't written yet prints nothing.
 */
public class BestiaryLoader {

    // ---------------- Part 1: writing and reading a file ----------------

    /** Writes bestiary.csv: a header line, then one enemy per line. */
    public static void createBestiaryFile() throws FileNotFoundException {
        // TODO
    }

    /** Prints every line of bestiary.csv. */
    public static void readAndPrint() throws FileNotFoundException {
        // TODO
    }

    // ---------------- Part 2: words and characters ----------------

    /** Prints each word (letters only) of a rune stone's inscription, one per line. */
    public static void extractWords() {
        // TODO
    }

    /** Counts uppercase letters, lowercase letters, digits, and whitespace in a rune, one character at a time. */
    public static void countCharacterTypes() {
        // TODO
    }

    // ---------------- Part 3: lines and numbers ----------------

    /** Reads bestiary.csv, skips the header, prints each enemy, then the total gold and XP. */
    public static void parseBestiary() throws FileNotFoundException {
        // TODO
    }

    // ---------------- Part 4: nextInt and nextLine ----------------

    /** Writes kills.txt: an enemy name on one line, how many were slain on the next. */
    public static void createKillsFile() throws FileNotFoundException {
        // TODO
    }

    /** Reads kills.txt and prints "Draugr: 3 slain" for each enemy. */
    public static void readKills() throws FileNotFoundException {
        // TODO
    }

    // ---------------- Part 5 (independent): two scanners ----------------

    /** Writes raids.txt: a raider's name (one or more words), then the gold from each raid. */
    public static void createRaidsFile() throws FileNotFoundException {
        // TODO
    }

    /** Prints each raider's total gold, using an outer scanner for lines and an inner one for tokens. */
    public static void parseRaids() throws FileNotFoundException {
        // TODO
    }

    // ---------------- Part 6 (independent): a formatted report ----------------

    /** Writes bestiary_report.txt as a table, then reads it back and prints it. */
    public static void writeReport() throws FileNotFoundException {
        // TODO
    }

    // ---------------- given: runs every part ----------------

    public static void main(String[] args) throws FileNotFoundException {
        System.out.println("==== Part 1 ====");
        createBestiaryFile();
        readAndPrint();
        System.out.println("==== Part 2 ====");
        extractWords();
        countCharacterTypes();
        System.out.println("==== Part 3 ====");
        parseBestiary();
        System.out.println("==== Part 4 ====");
        createKillsFile();
        readKills();
        System.out.println("==== Part 5 ====");
        createRaidsFile();
        parseRaids();
        System.out.println("==== Part 6 ====");
        writeReport();
    }
}
