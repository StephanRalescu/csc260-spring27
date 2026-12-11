/**
 * Anything in Niflheim that has HP and fights: the superclass of Hero and Enemy (Week 11).
 * Week 12 version plus raiseMaxHp for leveling up. GIVEN CODE for PA7: don't change this file.
 */
public class Character {
    private String name;
    private int hp;
    private int maxHp;
    private int attack;
    private int defense;

    /** A character at full health. Throws IllegalArgumentException for a blank name or impossible stats. */
    public Character(String name, int maxHp, int attack, int defense) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A character needs a name.");
        }
        if (maxHp <= 0 || attack < 0 || defense < 0) {
            throw new IllegalArgumentException("Impossible stats for " + name + ".");
        }
        this.name = name.strip();
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.attack = attack;
        this.defense = defense;
    }

    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public boolean isAlive() { return hp > 0; }

    /** Lowers HP by amount, never below 0. Negative amounts are ignored. */
    public final void takeDamage(int amount) {      // final: no subclass may change how damage works
        if (amount > 0) {
            hp = Math.max(0, hp - amount);
        }
    }

    /** Raises HP by amount, never above maxHp. Returns the HP actually gained. */
    /** Raises max HP, and current HP by the same amount (a level-up). Ignores amounts below 1. For subclasses only. */
    protected void raiseMaxHp(int amount) {
        if (amount > 0) {
            maxHp += amount;
            hp += amount;
        }
    }

    public int heal(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int before = hp;
        hp = Math.min(maxHp, hp + amount);
        return hp - before;
    }

    /** One status line, e.g. "Astrid     [##########] 30/30" */
    public String describe() {
        int filled = hp * 10 / maxHp;
        String bar = "[" + "#".repeat(filled) + "-".repeat(10 - filled) + "]";
        return String.format("%-10s %s %d/%d", name, bar, hp, maxHp);
    }
}
