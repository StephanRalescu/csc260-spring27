/**
 * Niflheim's hero. GIVEN CODE for PA3: don't change this file.
 *
 * This is the Hero class from the Week 5-6 lectures, with the stats PA1 and PA2 used:
 * attack and defense from 4 training points, gold, and one Healing Mead.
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
        this.name = name;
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
}
