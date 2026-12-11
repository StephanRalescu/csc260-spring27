import java.util.Arrays;

/**
 * CSC260 Spring 2027 — Week 7 In-Class: The Treasure Chest 
 * A chest of gem values: a partially filled int array.
 *
 * Name: ____________________
 *
 * Complete each part when your instructor says to begin. Keep every header as given.
 */
public class TreasureChest {
    public static final int CAPACITY = 10;

    private int[] gems = new int[CAPACITY];
    private int size = 0;

    // ---------------- given ----------------

    /** Adds a gem worth value gold. Returns false if the chest is full. */
    public boolean addGem(int value) {
        if (size == CAPACITY) {
            return false;
        }
        gems[size] = value;
        size++;
        return true;
    }

    public int getSize() {
        return size;
    }

    /** The gems in the chest, e.g. [30, 12, 45]. */
    public String contents() {
        return Arrays.toString(Arrays.copyOf(gems, size));
    }

    // ---------------- Part 1: sum, min, max, average ----------------

    public int total() {
        // TODO
        return 0;
    }

    /** The smallest gem, or 0 if the chest is empty. */
    public int smallest() {
        // TODO
        return 0;
    }

    /** The largest gem, or 0 if the chest is empty. */
    public int largest() {
        // TODO
        return 0;
    }

    /** The average gem value, or 0.0 if the chest is empty. */
    public double average() {
        // TODO
        return 0.0;
    }

    // ---------------- Part 2: removing ----------------

    /** Removes the gem at pos (0-based) by moving the last gem into its place. False if pos is invalid. */
    public boolean removeAt(int pos) {
        // TODO
        return false;
    }

    /** Removes every gem worth less than threshold, keeping the others in order. Returns how many were removed. */
    public int removeAllBelow(int threshold) {
        // TODO
        return 0;
    }

    // ---------------- Part 3: combining ----------------

    /** The dwarf's offer: the total minus the smallest gem (his fee). 0 if the chest is empty. */
    public int appraise() {
        // TODO
        return 0;
    }

    // ---------------- Part 4: discovering an algorithm ----------------

    /** Swaps the first and second halves. With an odd size, the middle gem stays in place. */
    public void swapHalves() {
        // TODO
    }
}
