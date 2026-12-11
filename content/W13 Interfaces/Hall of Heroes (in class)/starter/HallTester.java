import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Week 13 In-Class: HallTester (GIVEN — don't change it).
 * Each check prints "ok" or "DIFF" with what was expected. Comment out the parts you haven't reached.
 */
public class HallTester {
    private static int diffs = 0;

    private static void check(String label, Object actual, Object expected) {
        boolean same = String.valueOf(actual).equals(String.valueOf(expected));
        if (same) {
            System.out.println("  ok    " + label + ": " + actual);
        } else {
            System.out.println("  DIFF  " + label + ": " + actual + "   expected: " + expected);
            diffs++;
        }
    }

    private static String names(ArrayList<Score> list) {
        String result = "";
        for (Score s : list) {
            result += (result.isEmpty() ? "" : " ") + s.getName();
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println("==== Part 1: Score ====");
        Score astrid = new Score("Astrid", Score.VICTORY, 212, 140);
        Score bjorn = new Score("Bjorn", 2, 40, 61);
        Score halla = new Score("Halla", 3, 95, 120);
        Score sigrun = new Score("Sigrun", 3, 95, 98);
        Score ulf = new Score("Ulf", 3, 130, 150);
        check("toString", astrid, "Astrid       VICTORY     212 gold  140 turns");
        check("toString", bjorn, "Bjorn        depth 2      40 gold   61 turns");
        check("deeper first", astrid.compareTo(halla) < 0, true);
        check("deeper first", bjorn.compareTo(halla) > 0, true);
        check("same depth: more gold first", ulf.compareTo(halla) < 0, true);
        check("same depth and gold: fewer turns first", sigrun.compareTo(halla) < 0, true);
        check("everything equal: name A to Z", new Score("ann", 1, 5, 9).compareTo(new Score("Bo", 1, 5, 9)) < 0, true);
        check("a score compared with itself", halla.compareTo(halla), 0);
        String problem = "no exception";
        try {
            new Score("Eirik", 5, 10, 10);
        } catch (IllegalArgumentException e) {
            problem = e.getMessage();
        }
        check("depth 5", problem, "Depth must be 1-4, not 5.");

        System.out.println("==== Part 2: Leaderboard ====");
        Leaderboard hall = new Leaderboard();
        check("empty board", hall.show(5), "(no games yet)");
        check("rank of Bjorn", hall.add(bjorn), 1);
        check("rank of Halla", hall.add(halla), 1);
        check("rank of Ulf", hall.add(ulf), 1);
        check("rank of Sigrun", hall.add(sigrun), 2);
        check("rank of Astrid", hall.add(astrid), 1);
        check("size", hall.size(), 5);
        check("top 3", names(hall.top(3)), "Astrid Ulf Sigrun");
        check("top 10 of 5", names(hall.top(10)), "Astrid Ulf Sigrun Halla Bjorn");
        System.out.println(hall.show(3));
        System.out.println("Expected the three lines:");
        System.out.println(" 1. Astrid       VICTORY     212 gold  140 turns");
        System.out.println(" 2. Ulf          depth 3     130 gold  150 turns");
        System.out.println(" 3. Sigrun       depth 3      95 gold   98 turns");

        System.out.println("==== Part 3: Comparators ====");
        check("by name", names(hall.sortedBy(Score.BY_NAME)), "Astrid Bjorn Halla Sigrun Ulf");
        check("by gold (ties keep the board's order)", names(hall.sortedBy(Score.BY_GOLD)), "Astrid Ulf Sigrun Halla Bjorn");
        check("the board itself is unchanged", names(hall.top(5)), "Astrid Ulf Sigrun Halla Bjorn");

        System.out.println("==== Part 4: scores.csv ====");
        check("csv line", halla.toCsvLine(), "Halla,3,95,120");
        check("from a csv line", Score.fromCsvLine("Eirik,1,12,30"), "Eirik        depth 1      12 gold   30 turns");
        try {
            hall.save("hall_test.csv");
            try (PrintWriter out = new PrintWriter(new java.io.FileOutputStream("hall_test.csv", true))) {
                out.println("Grim,two,5,5");       // damaged: depth isn't a number
                out.println("");
                out.println("Gunnar,1,7");         // damaged: a field is missing
                out.println("Ragna,1,7,12");
            }
        } catch (FileNotFoundException e) {
            System.out.println("  Could not write hall_test.csv: " + e.getMessage());
        }
        Leaderboard loaded = Leaderboard.load("hall_test.csv");
        check("loaded", loaded.size() + " scores, " + loaded.getSkipped() + " skipped", "6 scores, 2 skipped");
        check("loaded order", names(loaded.top(10)), "Astrid Ulf Sigrun Halla Bjorn Ragna");
        Leaderboard none = Leaderboard.load("no_such_file.csv");
        check("missing file", none.size() + " scores, " + none.getSkipped() + " skipped", "0 scores, 0 skipped");

        System.out.println(diffs == 0 ? "Every check matches." : diffs + " check(s) differ.");
    }
}
