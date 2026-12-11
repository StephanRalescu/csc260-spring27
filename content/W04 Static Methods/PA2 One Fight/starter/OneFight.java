import java.util.Scanner;

/**
 * CSC260 Spring 2027 — PA2: One Fight
 * Niflheim, part 2.
 *
 * Name: ____________________
 *
 * Read the PA2 instructions first. Dice.java is given: don't change it.
 * Write each method below, test it, then write main.
 * Method headers must stay EXACTLY as given: the grader calls them directly.
 */
public class OneFight {
    // ---- Game rules (from the Niflheim design). Use these names, never the raw numbers. ----
    public static final int BASE_HP = 30;
    public static final int BASE_ATTACK = 5;
    public static final int BASE_DEFENSE = 2;
    public static final int TRAINING_POINTS = 4;
    public static final int MEAD_HEAL = 10;
    public static final int STARTING_MEAD = 1;

    public static final String ENEMY = "Draugr";
    public static final int ENEMY_HP = 18;
    public static final int ENEMY_ATTACK = 4;
    public static final int ENEMY_DEFENSE = 3;
    public static final int ENEMY_GOLD = 8;

    // ---------------------------------------------------------------- Part 1: combat math

    /** Damage from one hit: max(1, attack + roll - defense), doubled on a roll of 6. */
    public static int damage(int attack, int roll, int defense) {
        return 0; // TODO
    }

    /** HP left after taking damage. Never below 0. */
    public static int applyDamage(int hp, int damage) {
        return 0; // TODO
    }

    /** True when hp has reached 0. */
    public static boolean isDefeated(int hp) {
        return false; // TODO
    }

    /** HP after healing. Never above maxHp. */
    public static int heal(int hp, int maxHp, int amount) {
        return 0; // TODO
    }

    // ---------------------------------------------------------------- Part 2: display

    /** A 10-character health bar between brackets, e.g. [######----]. */
    public static String hpBar(int hp, int maxHp) {
        return ""; // TODO
    }

    /** Prints one status line, e.g. "Astrid   [##########] 30/30". Format: "%-8s %s %d/%d%n" */
    public static void printStatus(String name, int hp, int maxHp) {
        // TODO
    }

    // ---------------------------------------------------------------- Part 3: input

    /** Prompts until the player types attack or drink (any capitalization). Returns it in lowercase. */
    public static String readCommand(Scanner in) {
        return ""; // TODO
    }

    // ---------------------------------------------------------------- Part 4: turns

    /** The hero attacks: roll, compute damage, print what happened, and RETURN the enemy's new HP. */
    public static int heroAttacks(int heroAttack, int enemyHp) {
        return 0; // TODO
    }

    /** The enemy attacks: roll, compute damage, print what happened, and RETURN the hero's new HP. */
    public static int enemyAttacks(int heroDefense, int heroHp) {
        return 0; // TODO
    }

    // ---------------------------------------------------------------- Part 5: the fight

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        // TODO: setup (name, training points with validation, dice seed)
        // TODO: the hero's stats, HP, mead, the enemy's HP, the turn counter
        // TODO: the fight loop: status, command, the hero's action, the enemy's attack
        // TODO: the ending

        in.close();
    }
}
