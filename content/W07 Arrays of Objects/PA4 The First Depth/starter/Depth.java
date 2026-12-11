/**
 * CSC260 Spring 2027 — PA4: Depth
 *
 * Name: ____________________
 *
 * Keep every header EXACTLY as given: ExploreDepth and the grader call them.
 * A 5 x 5 grid of rooms and the hero's position in it.
 */
public class Depth {
    public static final int SIZE = 5;

    // TODO: private fields: the Room[][] grid, the hero's row and column, and the number of moves.

    /** Builds the rooms from SIZE strings of SIZE symbols. The hero starts on the '@' room, which counts as visited. */
    public Depth(String[] layout) {
        // TODO
    }

    public int getRow() {
        // TODO
        return 0;
    }
    public int getCol() {
        // TODO
        return 0;
    }
    public int getMoves() {
        // TODO
        return 0;
    }

    /** The room the hero is in. */
    public Room current() {
        // TODO
        return null;
    }

    /** The room at (r, c), or null if that's outside the grid. */
    public Room roomAt(int r, int c) {
        // TODO
        return null;
    }

    /**
     * Moves one room north ('n'), south ('s'), east ('e') or west ('w'), marks the new room visited,
     * and counts the move. Returns false, without moving, for a wall or any other character.
     */
    public boolean move(char dir) {
        // TODO
        return false;
    }

    /** SIZE lines of SIZE characters separated by spaces: '@' for the hero, otherwise each room's mapSymbol(). */
    public String map() {
        // TODO
        return "";
    }

    /** How many rooms were built from this layout symbol. */
    public int count(char symbol) {
        // TODO
        return 0;
    }

    /** The {row, col} of the first room (row by row) with this symbol, or null if there is none. */
    public int[] find(char symbol) {
        // TODO
        return null;
    }

    /** Every enemy still standing, row by row, in an array of exactly the right length. */
    public Enemy[] livingEnemies() {
        // TODO
        return new Enemy[0];
    }
}
