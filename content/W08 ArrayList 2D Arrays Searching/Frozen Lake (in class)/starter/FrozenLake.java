/**
 * CSC260 Spring 2027 — Week 8 In-Class: The Frozen Lake
 * Ice thickness, in hand-widths, measured across a frozen lake.
 *
 * Name: ____________________
 *
 * Complete each part when your instructor says to begin. Keep every header as given.
 * Never hard-code a size: use .length.
 */
public class FrozenLake {
    /** Ice at least this thick holds the hero. */
    public static final int SAFE = 3;

    // ---------------- Part 1: create and print ----------------

    /** The lake: 4 rows, 5 columns. */
    public static int[][] createLake() {
        // TODO: return the 4 x 5 lake from the handout
        return new int[0][0];
    }

    /** Prints "Row r:" and then each value in 3 columns. */
    public static void printLake(int[][] lake) {
        // TODO
    }

    // ---------------- Part 2: dimensions, rows, columns, safety ----------------

    public static int rowCount(int[][] lake) {
        // TODO
        return 0;
    }

    public static int colCount(int[][] lake, int row) {
        // TODO
        return 0;
    }

    /** The average thickness along one row. */
    public static double rowAverage(int[][] lake, int row) {
        // TODO
        return 0.0;
    }

    /** The total thickness down one column. */
    public static int colTotal(int[][] lake, int col) {
        // TODO
        return 0;
    }

    /** True if (row, col) is on the lake and the ice there is at least SAFE. Never throws. */
    public static boolean isSafe(int[][] lake, int row, int col) {
        // TODO
        return false;
    }

    /** How many places on the lake are safe. */
    public static int countSafe(int[][] lake) {
        // TODO: reuse isSafe
        return 0;
    }

    // ---------------- Part 3: ragged arrays ----------------

    /** Tunnels under the lake: each row is one tunnel, each value the ice in one stretch. */
    public static int[][] createTunnels() {
        // TODO: return the ragged tunnels from the handout
        return new int[0][0];
    }

    /** Prints "Tunnel r (length n):" and then each value in 3 columns. */
    public static void printTunnels(int[][] tunnels) {
        // TODO
    }

    /** The average of each tunnel, one per row. */
    public static double[] tunnelAverages(int[][] tunnels) {
        // TODO
        return new double[0];
    }

    // ---------------- Part 4: three dimensions ----------------

    /** Two days of measurements, each 2 rows x 3 columns: [day][row][col]. */
    public static int[][][] createDays() {
        // TODO: return the 2 x 2 x 3 measurements from the handout
        return new int[0][0][0];
    }

    /** Prints "Day d:" and then that day's grid, each value in 3 columns. */
    public static void printDays(int[][][] days) {
        // TODO
    }

    /** The average thickness of one spot (row, col) across all days. */
    public static double cellAverage(int[][][] days, int row, int col) {
        // TODO
        return 0.0;
    }
}
