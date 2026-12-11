import java.util.Scanner;

/**
 * CSC260 Spring 2027 — PA1: Character Creation
 * Niflheim, part 1.
 *
 * Name: ____________________
 *
 * Read the PA1 instructions first. Complete the parts in order and test after each part.
 * Your output must match the sample runs EXACTLY (spacing included); the autograder compares them.
 * The file must be named CharacterCreation.java.
 */
public class CharacterCreation {
    public static void main(String[] args) {
        // ---- Game rules (from the Niflheim design). Use these names, never the raw numbers. ----
        final int BASE_HP = 30;
        final int BASE_ATTACK = 5;
        final int BASE_DEFENSE = 2;
        final int BASE_GOLD = 10;
        final int TRAINING_POINTS = 4;
        final int PREVIEW_ROLL = 3;
        final int CARD_WIDTH = 30;

        Scanner in = new Scanner(System.in);

        // ---- Part 1: input ----
        System.out.println("=== NIFLHEIM: CHARACTER CREATION ===");
        // TODO 1a: prompt "Your hero's name: " and read the whole line (strip extra spaces)
        // TODO 1b: prompt "Home village: " and read the whole line
        // TODO 1c: prompt "Training points for ATTACK (0-4): " and read an int
        //          (build the prompt from TRAINING_POINTS, don't type the 4)
        // TODO 1d: if the points are below 0 or above TRAINING_POINTS, print
        //          "Training points must be 0-4. Using 2." and use 2

        // ---- Part 2: stats ----
        // TODO 2a: defense points = the training points NOT spent on attack
        // TODO 2b: attack, defense, and hp
        // TODO 2c: name and village with a capital first letter and the rest lowercase

        // ---- Part 3: character sheet ----
        // TODO 3: print the card exactly as in the sample runs.
        //         Every line between the borders is printed with "|%-30s|%n".
        //         The HP bar is 10 '#' characters (the hero starts at full health).

        // ---- Part 4: fight preview, every roll = PREVIEW_ROLL ----
        // For each enemy (hp/attack/defense):  Draugr 18/4/3   Frost Wolf 12/5/1   Troll 30/6/2   Jotunn 60/8/4
        //   dealt   = damage the hero deals per hit       = max(1, heroAttack + roll - enemyDefense)
        //   hits    = hits the hero needs to defeat it    = enemyHp / dealt, rounded UP
        //   taken   = damage the hero takes per hit       = max(1, enemyAttack + roll - heroDefense)
        //   survive = hits the hero can take before 0 HP  = heroHp / taken, rounded UP
        // TODO 4: compute the four values for each of the four enemies

        // ---- Part 5: verdicts ----
        // The hero strikes first, so the hero wins if hits <= survive. Otherwise the verdict is AVOID.
        // TODO 5a: a verdict String for each enemy
        // TODO 5b: print the preview table exactly as in the sample runs.
        //          Header:  "%-11s %5s %5s %6s %7s  %s%n"
        //          Rows:    "%-11s %5d %5d %6d %7d  %s%n"

        in.close();
    }
}
