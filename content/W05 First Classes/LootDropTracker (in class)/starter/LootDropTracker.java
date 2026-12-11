/**
 * ============================================================
 *  CSC260 — Week 5 In-Class Assignment: LootDropTracker (Niflheim)
 *  Topic: Modeling a Real-World System with Objects
 *  Goes with the lecture notebook "3 Modeling the Hero"
 * ============================================================
 *
 *  Instructions:
 *  Complete each part AFTER the corresponding lecture section.
 *  Parts 1–4 are completed during class. Part 5 is independent
 *  work to be finished outside of class.
 *
 *  Do NOT skip ahead — each part builds on the previous one
 *  and on the lecture material just covered.
 *
 *  Scenario:
 *  In Niflheim, every defeated enemy drops loot worth some gold.
 *  You are building the LootDropTracker the game uses to keep
 *  score during a descent: it records each drop, counts the drops,
 *  totals the gold, and computes the average drop value.
 *  It is reset at the start of each new descent.
 *  Gold coins are whole numbers, so gold is an int.
 * ============================================================
 */

public class LootDropTracker {

    // ========================================================
    //  PART 1 — Public Interface
    //  (Begin after Sections 1-2: Discovery & Specification)
    //
    //  A LootDropTracker must:
    //    - Accept a loot drop value (whole gold coins) as input
    //    - Track the number of drops collected
    //    - Calculate the total gold earned
    //    - Calculate the average gold per drop
    //    - Reset at the start of a new descent
    //
    //  TODO: For each method below, fill in the correct
    //        return type and parameter list. Write ONLY the
    //        method signature and a stub body (return a
    //        placeholder if needed). Classify each method
    //        as Accessor or Mutator in its Javadoc comment.
    // ========================================================

    /** Records a loot drop worth the given gold value.  Type: _______ */
    // TODO: write the method signature and an empty body


    /** Returns the total gold earned across all drops.  Type: _______ */
    // TODO: write the method signature; return a placeholder


    /** Returns the number of loot drops collected.  Type: _______ */
    // TODO: write the method signature; return a placeholder


    /** Returns the average gold per drop, or 0.0 if none collected.  Type: _______ */
    // TODO: write the method signature; return a placeholder


    /** Resets the tracker for a new descent.  Type: _______ */
    // TODO: write the method signature and an empty body



    // ========================================================
    //  PART 2 — Implementation
    //  (Begin after Section 3: Implementation / Encapsulation)
    //
    //  TODO:
    //  1. Declare private instance variables for:
    //       - the number of drops collected  (int)
    //       - the total gold earned  (int: coins are whole)
    //     Place them at the TOP of the class (move above Part 1).
    //
    //  2. Write a no-argument constructor that initializes
    //     both instance variables to their starting values.
    //     Use this. to refer to instance variables.
    //
    //  3. Implement the bodies of all five methods from Part 1.
    //       - collectLoot: increment drop count, add gold to total
    //       - getTotalGold: return the total
    //       - getDropCount: return the count
    //       - getAverageValue: return total / count as a double
    //           (careful: int / int!  and return 0.0 if count is 0)
    //       - reset: set both variables back to starting values
    // ========================================================

    // TODO: constructor here



    // ========================================================
    //  PART 3 — Using Objects
    //  (Begin after Section 4: Use)
    //
    //  In the main method below:
    //  1. Create a LootDropTracker called "soloRun"
    //  2. Collect loot drops: 150, 275, 80
    //  3. Print the drop count, total gold, and average value
    //  4. Call reset(), then print count and total to verify
    //  5. Create a SECOND tracker called "squadRun"
    //  6. Collect loot drops: 500, 320
    //  7. Print both trackers' drop counts to show independence
    //
    //  Expected output:
    //    --- Solo Run Loot ---
    //    Drops: 3
    //    Total gold: 505
    //    Average value: 168.33
    //    --- After Reset ---
    //    Drops: 0
    //    Total gold: 0
    //    --- Object Independence ---
    //    Solo drops: 0
    //    Squad drops: 2
    // ========================================================

    public static void main(String[] args) {
        // TODO: Part 3 — write your test code here



        // ----- Part 4 tests (uncomment after completing Part 4) -----
        // System.out.println("\n--- Extension Tests ---");
        // LootDropTracker extTest = new LootDropTracker();
        // extTest.collectLoot(200);
        // extTest.collectLoot(450);
        // extTest.collectLoot(30);
        // System.out.printf("Before salvage: Avg = %.2f%n", extTest.getAverageValue());
        // extTest.salvageWorst();
        // System.out.printf("After salvage:  Avg = %.2f%n", extTest.getAverageValue());
        // extTest.applyMultiplier(2);
        // System.out.println("After 2x multiplier: Total = " + extTest.getTotalGold());

        // ----- Part 5 tests (uncomment after completing Part 5) -----
        // System.out.println("\n--- Independent Work Tests ---");
        // LootDropTracker tierTest = new LootDropTracker();
        // tierTest.collectLoot(300);
        // tierTest.collectLoot(250);
        // tierTest.collectLoot(400);
        // System.out.printf("Average: %.2f%n", tierTest.getAverageValue());
        // System.out.println("Rarity:  " + tierTest.getRarityTier());
        // tierTest.addBonusDrop(50);
        // System.out.printf("After bonus - Average: %.2f%n", tierTest.getAverageValue());
        // System.out.println("After bonus - Rarity:  " + tierTest.getRarityTier());
    }


    // ========================================================
    //  PART 4 — Extensions
    //  (Begin after Section 5: Extension)
    //
    //  4a. Add a method: public void salvageWorst()
    //      - Removes the lowest-value loot drop from the total
    //      - Decrements the drop count by 1
    //      - Hint: you need a new private instance variable
    //        to track the worst (lowest) drop seen so far.
    //        Update it inside collectLoot().
    //        Initialize it appropriately in the constructor
    //        (Integer.MAX_VALUE is larger than any real drop).
    //      - After salvaging, reset worstDrop for future use.
    //      - If no drops collected, do nothing.
    //
    //  4b. Add a method: public void applyMultiplier(int factor)
    //      - Multiplies the total gold by the given factor
    //      - Does NOT change the drop count
    //      - Represents Odin's blessing: the whole haul doubles or triples
    //      - Example: applyMultiplier(2) on total 650
    //                 → total becomes 1300
    //
    //  After implementing, uncomment the Part 4 tests in main.
    //
    //  Expected output for Part 4 tests:
    //    Before salvage: Avg = 226.67
    //    After salvage:  Avg = 325.00
    //    After 2x multiplier: Total = 1300
    // ========================================================

    // TODO: salvageWorst() here

    // TODO: applyMultiplier(int factor) here



    // ========================================================
    //  PART 5 — Independent Work  (Complete outside of class)
    //
    //  5a. Add a method: public String getRarityTier()
    //      - Returns a rarity tier based on the average drop:
    //            400 and above  → "Legendary"
    //            250–399        → "Epic"
    //            100–249        → "Rare"
    //            below 100      → "Common"
    //      - If no drops collected, return "N/A"
    //      - This is an accessor method.
    //
    //  5b. Add a method: public void addBonusDrop(int gold)
    //      - Adds bonus gold to the total WITHOUT incrementing
    //        the drop count.
    //      - Represents the Jarl's quest reward.
    //      - This is a mutator method.
    //
    //  After implementing, uncomment the Part 5 tests in main.
    //
    //  Expected output for Part 5 tests:
    //    Average: 316.67
    //    Rarity:  Epic
    //    After bonus - Average: 333.33
    //    After bonus - Rarity:  Epic
    // ========================================================

    // TODO: getRarityTier() here

    // TODO: addBonusDrop(int gold) here

}
