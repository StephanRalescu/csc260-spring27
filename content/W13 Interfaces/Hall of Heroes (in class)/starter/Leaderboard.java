import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

/** The Hall of Heroes: every recorded game, kept in natural order.  */
public class Leaderboard {
    public static final String HEADER = "name,depthReached,gold,turns";

    private ArrayList<Score> scores;
    private int skipped;          // damaged lines skipped by load

    public Leaderboard() {
        scores = new ArrayList<>();
        skipped = 0;
    }

    public int size() { return scores.size(); }
    public int getSkipped() { return skipped; }

    /** Adds the score, keeps the board sorted, and returns its rank (1 = best). */
    public int add(Score score) {
        // TODO Part 2
        return 0;
    }

    /** The best n scores (fewer if there aren't n), best first, in a new list. */
    public ArrayList<Score> top(int n) {
        // TODO Part 2
        return new ArrayList<>();
    }

    /** Every score in the given order, in a new list; the board itself stays in natural order. */
    public ArrayList<Score> sortedBy(Comparator<Score> order) {
        // TODO Part 3
        return new ArrayList<>(scores);
    }

    /** The best n scores, numbered from 1, one per line; "(no games yet)" for an empty board. */
    public String show(int n) {
        // TODO Part 2
        return "";
    }

    /** Writes the header, then one line per score, best first. */
    public void save(String filename) throws FileNotFoundException {
        // TODO Part 4
    }

    /**
     * Reads a board saved by save. A missing file means no games yet: an empty board, no exception.
     * Blank lines and the header are ignored; damaged lines are skipped and counted.
     */
    public static Leaderboard load(String filename) {
        // TODO Part 4
        return new Leaderboard();
    }
}
