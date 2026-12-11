import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * PA7: Niflheim's hero, now with levels, a pack, equipment, and wards.
 * Built on the Week 11 Hero: the mead counter is gone (Healing Mead is an item in the pack now).
 * Write every method marked TODO; keep every header exactly as it is.
 */
public class Hero extends Character {
    public static final int BASE_HP = 30;
    public static final int BASE_ATTACK = 5;
    public static final int BASE_DEFENSE = 2;
    public static final int BASE_GOLD = 10;
    public static final int TRAINING_POINTS = 4;
    public static final int MAX_LEVEL = 5;
    public static final int[] XP_TABLE = {0, 100, 250, 450, 700};   // XP needed for levels 1 to 5
    public static final int LEVEL_HP = 5;                            // max HP gained per level

    private int gold;
    private int level;
    private int xp;
    private Pack pack;
    private Weapon weapon;      // null when none is equipped
    private Armor armor;        // null when none is equipped
    private int ward;           // extra defense until the fight ends

    /** A new hero: level 1, no XP, BASE_GOLD gold, a pack holding one Healing Mead, nothing equipped. */
    public Hero(String name, int attackPoints) {
        super(checkName(name), BASE_HP, BASE_ATTACK + checkPoints(attackPoints),
              BASE_DEFENSE + (TRAINING_POINTS - attackPoints));
        gold = BASE_GOLD;
        level = 1;
        xp = 0;
        pack = new Pack();
        pack.add(Items.create("Healing Mead"));
        weapon = null;
        armor = null;
        ward = 0;
    }

    /** A new hero with 2 points in attack and 2 in defense. */
    public Hero(String name) {
        this(name, 2);
    }

    /** A hero restored from a save line: an empty pack and nothing equipped (GameFiles adds those). */
    private Hero(String name, int hp, int maxHp, int attack, int defense, int gold, int level, int xp) {
        super(checkName(name), maxHp, attack, defense);
        if (hp < 0 || hp > maxHp) {
            throw new IllegalArgumentException("Saved HP " + hp + "/" + maxHp + " is impossible.");
        }
        if (gold < 0 || xp < 0) {
            throw new IllegalArgumentException("Saved gold and XP can't be negative.");
        }
        // TODO: throw IllegalArgumentException if level is outside 1-MAX_LEVEL, or doesn't match xp (see XP_TABLE)
        takeDamage(maxHp - hp);
        this.gold = gold;
        this.level = level;
        this.xp = xp;
        pack = new Pack();
        weapon = null;
        armor = null;
        ward = 0;
    }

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

    // ---- gold ----
    public int getGold() { return gold; }

    public void addGold(int amount) {
        if (amount > 0) {
            gold += amount;
        }
    }

    /** Pays amount and returns true, or returns false (paying nothing) if the hero has less gold or amount is negative. */
    public boolean spendGold(int amount) {
        return false;   // TODO
    }

    // ---- levels ----
    public int getLevel() { return level; }
    public int getXp() { return xp; }

    /**
     * Adds XP (ignoring amounts below 1) and levels up as many times as the XP_TABLE allows,
     * up to MAX_LEVEL. Each level raises max HP (and HP) by LEVEL_HP. Returns the levels gained.
     */
    public int gainXp(int amount) {
        return 0;       // TODO: raiseMaxHp (from Character) does the HP part
    }

    // ---- equipment, wards, and the stats they change ----
    public Weapon getWeapon() { return weapon; }
    public Armor getArmor() { return armor; }
    public int getWard() { return ward; }

    /** Equips w and returns the weapon it replaces (or null). Throws IllegalArgumentException for null. */
    public Weapon equip(Weapon w) {
        return null;    // TODO
    }

    /** Equips a and returns the armor it replaces (or null). Throws IllegalArgumentException for null. */
    public Armor equip(Armor a) {
        return null;    // TODO
    }

    /** Adds amount (if positive) to the hero's defense until endFight. */
    public void ward(int amount) {
        // TODO
    }

    /** Ends the fight: any ward fades. */
    public void endFight() {
        // TODO
    }

    /** Base attack, +1 per level above 1, plus the weapon's bonus. */
    @Override
    public int getAttack() {
        return super.getAttack();     // TODO: + level bonus + weapon bonus
    }

    /** Base defense, plus the armor's bonus and any ward. */
    @Override
    public int getDefense() {
        return super.getDefense();    // TODO: + armor bonus + ward
    }

    public Pack getPack() { return pack; }

    // ---- saving ----
    /** HERO,name,hp,maxHp,attack,defense,gold,level,xp with the BASE attack and defense (no level, gear, or ward). */
    public String toSaveLine() {
        return "HERO," + getName();    // TODO: all nine fields
    }

    /** Rebuilds a hero from a line written by toSaveLine. Throws IllegalArgumentException if the line is damaged or impossible. */
    public static Hero fromSaveLine(String line) {
        // TODO: read the nine fields as Week 9's Hero.fromSaveLine read its eight,
        // and call the private constructor above
        throw new IllegalArgumentException("fromSaveLine isn't written yet");
    }
}
