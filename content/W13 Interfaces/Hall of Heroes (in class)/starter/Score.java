import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * One finished game on the Hall of Heroes. (Week 13 In-Class: Hall of Heroes)
 * Natural order: deeper first, then more gold, then fewer turns, then name A to Z.
 */
public class Score implements Comparable<Score> {
    public static final int VICTORY = 4;     // depthReached for a hero who defeated the Jotunn

    // TODO Part 3: replace null with a comparator.
    /** Alphabetical by name, ignoring capitals. */
    public static final Comparator<Score> BY_NAME = null;
    /** Most gold first. */
    public static final Comparator<Score> BY_GOLD = null;

    private String name;
    private int depthReached;
    private int gold;
    private int turns;

    /** Throws IllegalArgumentException for a blank name or one with a comma, a depth outside 1-4, or negative gold or turns. */
    public Score(String name, int depthReached, int gold, int turns) {
        if (name == null || name.isBlank() || name.contains(",")) {
            throw new IllegalArgumentException("A score needs a name without commas.");
        }
        if (depthReached < 1 || depthReached > VICTORY) {
            throw new IllegalArgumentException("Depth must be 1-" + VICTORY + ", not " + depthReached + ".");
        }
        if (gold < 0 || turns < 0) {
            throw new IllegalArgumentException("Gold and turns can't be negative.");
        }
        this.name = name.strip();
        this.depthReached = depthReached;
        this.gold = gold;
        this.turns = turns;
    }

    public String getName() { return name; }
    public int getDepthReached() { return depthReached; }
    public int getGold() { return gold; }
    public int getTurns() { return turns; }
    public boolean isVictory() { return depthReached == VICTORY; }

    /** Negative if this score ranks above other, positive if below, 0 if they tie on everything. */
    @Override
    public int compareTo(Score other) {
        return 0;            // TODO Part 1: deeper first, then more gold, then fewer turns, then name
    }

    /** For example "Astrid       VICTORY     212 gold  140 turns" or "Bjorn        depth 2      40 gold   61 turns". */
    @Override
    public String toString() {
        return "TODO";       // TODO Part 1: use String.format with %-12s %-9s %5d gold %4d turns
    }

    /** name,depthReached,gold,turns */
    public String toCsvLine() {
        return name + "," + depthReached + "," + gold + "," + turns;
    }

    /** Rebuilds a score from a line written by toCsvLine. Throws IllegalArgumentException if the line is damaged. */
    public static Score fromCsvLine(String line) {
        Scanner fields = new Scanner(line);
        fields.useDelimiter(",");
        try {
            String name = fields.next();
            int depth = fields.nextInt();
            int gold = fields.nextInt();
            int turns = fields.nextInt();
            if (fields.hasNext()) {
                throw new IllegalArgumentException("Too many fields: " + line);
            }
            return new Score(name, depth, gold, turns);
        } catch (NoSuchElementException e) {
            throw new IllegalArgumentException("Damaged score line: " + line);
        }
    }
}
