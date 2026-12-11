/**
 * CSC260 Spring 2027 — Week 7 In-Class: ChestTester (GIVEN — don't change it)
 * Prints each actual value followed by the expected value.
 */
public class ChestTester {
    public static TreasureChest makeChest(int... values) {
        TreasureChest chest = new TreasureChest();
        for (int v : values) {
            chest.addGem(v);
        }
        return chest;
    }

    public static void main(String[] args) {
        System.out.println("==== Part 1 ====");
        TreasureChest chest = makeChest(30, 12, 45, 7, 20, 12, 50);
        System.out.println("Chest: " + chest.contents());
        System.out.println("Total: " + chest.total() + "   Expected: 176");
        System.out.println("Smallest: " + chest.smallest() + "   Expected: 7");
        System.out.println("Largest: " + chest.largest() + "   Expected: 50");
        System.out.printf("Average: %.2f   Expected: 25.14%n", chest.average());
        TreasureChest empty = new TreasureChest();
        System.out.println("Empty chest: " + empty.total() + ", " + empty.largest() + ", " + empty.average()
                + "   Expected: 0, 0, 0.0");

        System.out.println("==== Part 2 ====");
        System.out.println("removeAt(1): " + chest.removeAt(1) + " -> " + chest.contents()
                + "   Expected: true -> [30, 50, 45, 7, 20, 12]");
        System.out.println("removeAt(6): " + chest.removeAt(6) + "   Expected: false");
        System.out.println("removeAllBelow(15): " + chest.removeAllBelow(15) + " -> " + chest.contents()
                + "   Expected: 2 -> [30, 50, 45, 20]");

        System.out.println("==== Part 3 ====");
        System.out.println("Appraise: " + chest.appraise() + "   Expected: 125");
        System.out.println("Appraise empty: " + empty.appraise() + "   Expected: 0");

        System.out.println("==== Part 4 ====");
        TreasureChest even = makeChest(1, 2, 3, 4, 5, 6);
        even.swapHalves();
        System.out.println("Even: " + even.contents() + "   Expected: [4, 5, 6, 1, 2, 3]");
        TreasureChest odd = makeChest(1, 2, 3, 4, 5, 6, 7);
        odd.swapHalves();
        System.out.println("Odd: " + odd.contents() + "   Expected: [5, 6, 7, 4, 1, 2, 3]");
        TreasureChest one = makeChest(9);
        one.swapHalves();
        System.out.println("One gem: " + one.contents() + "   Expected: [9]");
    }
}
