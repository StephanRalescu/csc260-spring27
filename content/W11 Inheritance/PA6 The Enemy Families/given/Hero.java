import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Niflheim's hero: a Character with gold and mead, built from training points (Week 11).
 * Saving and loading work as in Week 9. GIVEN CODE for PA6: don't change this file.
 */
public class Hero extends Character {
    public static final int BASE_HP = 30;
    public static final int BASE_ATTACK = 5;
    public static final int BASE_DEFENSE = 2;
    public static final int BASE_GOLD = 10;
    public static final int TRAINING_POINTS = 4;
    public static final int MEAD_HEAL = 10;

    private int gold;
    private int mead;

    /** A new hero at full health. attackPoints (0-4) go to attack; the rest go to defense. */
    public Hero(String name, int attackPoints) {
        super(checkName(name), BASE_HP, BASE_ATTACK + checkPoints(attackPoints),
              BASE_DEFENSE + (TRAINING_POINTS - attackPoints));
        this.gold = BASE_GOLD;
        this.mead = 1;
    }

    /** A new hero with 2 points in attack and 2 in defense. */
    public Hero(String name) {
        this(name, 2);
    }

    /** A hero restored from a save file. */
    private Hero(String name, int hp, int maxHp, int attack, int defense, int gold, int mead) {
        super(name, maxHp, attack, defense);
        if (hp < 0 || hp > maxHp) {
            throw new IllegalArgumentException("Saved HP " + hp + "/" + maxHp + " is impossible.");
        }
        if (gold < 0 || mead < 0) {
            throw new IllegalArgumentException("Saved stats can't be negative.");
        }
        takeDamage(maxHp - hp);
        this.gold = gold;
        this.mead = mead;
    }

    // super(...) must come first in a constructor, so checks on its arguments happen in static helpers.
    private static String checkName(String name) {
        if (name != null && name.contains(",")) {
            throw new IllegalArgumentException("A hero's name can't contain a comma.");
        }
        return name;
    }

    private static int checkPoints(int attackPoints) {
        if (attackPoints < 0 || attackPoints > TRAINING_POINTS) {
            throw new IllegalArgumentException("Training points must be 0-" + TRAINING_POINTS + ", not " + attackPoints + ".");
        }
        return attackPoints;
    }

    public int getGold() { return gold; }
    public int getMead() { return mead; }

    public void addGold(int amount) {
        if (amount > 0) {
            gold += amount;
        }
    }

    /** Drinks a Healing Mead if one is left. Returns the HP recovered, or -1 if the flask is empty. */
    public int drinkMead() {
        if (mead == 0) {
            return -1;
        }
        mead--;
        return heal(MEAD_HEAL);
    }

    /** HERO,name,hp,maxHp,attack,defense,gold,mead */
    public String toSaveLine() {
        return "HERO," + getName() + "," + getHp() + "," + getMaxHp() + "," + getAttack() + ","
                + getDefense() + "," + gold + "," + mead;
    }

    /** Rebuilds a hero from a line written by toSaveLine. Throws IllegalArgumentException if the line is damaged. */
    public static Hero fromSaveLine(String line) {
        Scanner fields = new Scanner(line);
        fields.useDelimiter(",");
        try {
            if (!fields.next().equals("HERO")) {
                throw new IllegalArgumentException("Expected a HERO line, found: " + line);
            }
            String name = fields.next();
            int hp = fields.nextInt();
            int maxHp = fields.nextInt();
            int attack = fields.nextInt();
            int defense = fields.nextInt();
            int gold = fields.nextInt();
            int mead = fields.nextInt();
            if (fields.hasNext()) {
                throw new IllegalArgumentException("Too many fields in: " + line);
            }
            return new Hero(name, hp, maxHp, attack, defense, gold, mead);
        } catch (NoSuchElementException e) {
            throw new IllegalArgumentException("Damaged HERO line: " + line);
        }
    }
}
