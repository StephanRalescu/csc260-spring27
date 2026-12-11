import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Niflheim's hero, as built in the Week 9 lectures: the Week 5-6 hero plus
 * validation (exceptions) and saving/loading one line of a save file (file I/O).
 * GIVEN CODE for PA5: don't change this file.
 */
public class Hero {
    public static final int BASE_HP = 30;
    public static final int BASE_ATTACK = 5;
    public static final int BASE_DEFENSE = 2;
    public static final int BASE_GOLD = 10;
    public static final int TRAINING_POINTS = 4;
    public static final int MEAD_HEAL = 10;

    private String name;
    private int hp;
    private int maxHp;
    private int attack;
    private int defense;
    private int gold;
    private int mead;

    /** A new hero at full health. attackPoints (0-4) go to attack; the rest go to defense. */
    public Hero(String name, int attackPoints) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A hero needs a name.");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("A hero's name can't contain a comma.");
        }
        if (attackPoints < 0 || attackPoints > TRAINING_POINTS) {
            throw new IllegalArgumentException("Training points must be 0-" + TRAINING_POINTS + ", not " + attackPoints + ".");
        }
        this.name = name.strip();
        this.maxHp = BASE_HP;
        this.hp = BASE_HP;
        this.attack = BASE_ATTACK + attackPoints;
        this.defense = BASE_DEFENSE + (TRAINING_POINTS - attackPoints);
        this.gold = BASE_GOLD;
        this.mead = 1;
    }

    /** A new hero with 2 points in attack and 2 in defense. */
    public Hero(String name) {
        this(name, 2);
    }

    /** A hero restored from a save file. Every value is checked. */
    private Hero(String name, int hp, int maxHp, int attack, int defense, int gold, int mead) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("The saved hero has no name.");
        }
        if (maxHp <= 0 || hp < 0 || hp > maxHp) {
            throw new IllegalArgumentException("Saved HP " + hp + "/" + maxHp + " is impossible.");
        }
        if (attack < 0 || defense < 0 || gold < 0 || mead < 0) {
            throw new IllegalArgumentException("Saved stats can't be negative.");
        }
        this.name = name;
        this.hp = hp;
        this.maxHp = maxHp;
        this.attack = attack;
        this.defense = defense;
        this.gold = gold;
        this.mead = mead;
    }

    public void takeDamage(int amount) {
        if (amount < 0) {
            return;
        }
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        if (amount < 0) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }

    /** Drinks a Healing Mead if one is left. Returns the HP recovered, or -1 if the flask is empty. */
    public int drinkMead() {
        if (mead == 0) {
            return -1;
        }
        mead--;
        int before = hp;
        heal(MEAD_HEAL);
        return hp - before;
    }

    public void addGold(int amount) {
        if (amount > 0) {
            gold += amount;
        }
    }

    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public int getGold() { return gold; }
    public int getMead() { return mead; }
    public boolean isAlive() { return hp > 0; }

    /** One status line, e.g. "Astrid     [##########] 30/30" */
    public String describe() {
        int filled = hp * 10 / maxHp;
        String bar = "[" + "#".repeat(filled) + "-".repeat(10 - filled) + "]";
        return String.format("%-10s %s %d/%d", name, bar, hp, maxHp);
    }

    /** The hero as one line of a save file: HERO,name,hp,maxHp,attack,defense,gold,mead */
    public String toSaveLine() {
        return "HERO," + name + "," + hp + "," + maxHp + "," + attack + "," + defense + "," + gold + "," + mead;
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
        } catch (NoSuchElementException e) {      // also catches InputMismatchException
            throw new IllegalArgumentException("Damaged HERO line: " + line);
        }
    }
}
