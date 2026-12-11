import java.util.Arrays;

/** CSC260 Spring 2027 — Week 8 In-Class: LakeTester (GIVEN — don't change it). Compare each line with "Expected". */
public class LakeTester {
    public static void main(String[] args) {
        System.out.println("==== Part 1 ====");
        int[][] lake = FrozenLake.createLake();
        FrozenLake.printLake(lake);

        System.out.println("==== Part 2 ====");
        System.out.println("Rows: " + FrozenLake.rowCount(lake) + ", columns in row 0: " + FrozenLake.colCount(lake, 0)
                + "   Expected: Rows: 4, columns in row 0: 5");
        System.out.printf("Row 1 average: %.2f   Expected: 3.80%n", FrozenLake.rowAverage(lake, 1));
        System.out.println("Column 1 total: " + FrozenLake.colTotal(lake, 1) + "   Expected: 9");
        System.out.println("Safe at (0,0), (0,2), (3,4), (4,0), (0,-1): " + FrozenLake.isSafe(lake, 0, 0) + " "
                + FrozenLake.isSafe(lake, 0, 2) + " " + FrozenLake.isSafe(lake, 3, 4) + " "
                + FrozenLake.isSafe(lake, 4, 0) + " " + FrozenLake.isSafe(lake, 0, -1)
                + "   Expected: true false true false false");
        System.out.println("Safe places: " + FrozenLake.countSafe(lake) + "   Expected: 13");

        System.out.println("==== Part 3 ====");
        int[][] tunnels = FrozenLake.createTunnels();
        FrozenLake.printTunnels(tunnels);
        System.out.println("Averages: " + Arrays.toString(FrozenLake.tunnelAverages(tunnels))
                + "   Expected: [3.0, 3.0, 6.0, 2.0]");

        System.out.println("==== Part 4 ====");
        int[][][] days = FrozenLake.createDays();
        FrozenLake.printDays(days);
        System.out.println("Average at (0,0): " + FrozenLake.cellAverage(days, 0, 0) + "   Expected: 4.5");
        System.out.println("Average at (1,1): " + FrozenLake.cellAverage(days, 1, 1) + "   Expected: 0.5");
    }
}
