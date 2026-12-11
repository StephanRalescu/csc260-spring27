/**
 * CSC260 Spring 2027 — PA3: The Enemy class
 * Niflheim, part 3.
 *
 * Name: ____________________
 *
 * Read the PA3 instructions first. Hero.java, Dice.java and Encounter.java are given:
 * don't change them. Encounter only works once every member below is written.
 * Keep every header EXACTLY as given: Encounter and the grader call them directly.
 */
public class Enemy {

    // ---- class-wide state ----
    // TODO: a private static int that counts every Enemy ever constructed

    // ---- instance variables ----
    // TODO: private fields for name, hp, maxHp, attack, defense, gold, xp

    // ---- constructors ----

    /** A new enemy at full health. Counts toward the enemy count. */
    public Enemy(String name, int maxHp, int attack, int defense, int gold, int xp) {
        // TODO
    }

    /** An enemy with no gold and no XP. Must call the other constructor with this(...). */
    public Enemy(String name, int maxHp, int attack, int defense) {
        // TODO
    }

    /**
     * Creates one of Niflheim's standard enemies from its type name, in any capitalization,
     * or returns null if there is no such enemy. See the stats table in the instructions.
     */
    public static Enemy spawn(String type) {
        return null; // TODO
    }

    // ---- accessors ----
    public String getName() { return ""; }   // TODO
    public int getHp() { return 0; }         // TODO
    public int getMaxHp() { return 0; }      // TODO
    public int getAttack() { return 0; }     // TODO
    public int getDefense() { return 0; }    // TODO
    public int getGold() { return 0; }       // TODO
    public int getXp() { return 0; }         // TODO

    /** How many Enemy objects have been constructed so far. */
    public static int getEnemyCount() {
        return 0; // TODO
    }

    /** True when HP has reached 0. */
    public boolean isDefeated() {
        return false; // TODO
    }

    // ---- mutators ----

    /** Lowers HP by amount, never below 0. Negative amounts are ignored. */
    public void takeDamage(int amount) {
        // TODO
    }

    /**
     * The enemy attacks the hero: rolls Dice.roll(6), works out the damage against the hero's
     * defense (doubled on a 6), damages the hero, prints what happened, and returns the damage.
     */
    public int strike(Hero hero) {
        return 0; // TODO
    }

    // ---- display ----

    /** A 10-character health bar between brackets, e.g. [######----]. Same rule as PA2. */
    public String hpBar() {
        return "[]"; // TODO
    }

    /** One status line: String.format("%-10s %s %d/%d", ...), e.g. "Draugr     [##########] 18/18". */
    public String describe() {
        return ""; // TODO
    }
}
