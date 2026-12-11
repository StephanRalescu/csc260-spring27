/**
 * An enemy: a Character that carries gold and XP and takes a turn against the hero (Week 12).
 * Enemy is abstract: there is no "plain" enemy, only kinds of enemies, and every kind must say
 * what it does on its turn. GIVEN CODE for PA7: don't change this file.
 */
public abstract class Enemy extends Character {
    private int gold;
    private int xp;

    public Enemy(String name, int maxHp, int attack, int defense, int gold, int xp) {
        super(name, maxHp, attack, defense);
        this.gold = gold;
        this.xp = xp;
    }

    public int getGold() { return gold; }
    public int getXp() { return xp; }
    public boolean isDefeated() { return !isAlive(); }

    /** What this enemy does on its turn. Every subclass must define it. */
    public abstract void takeTurn(Hero hero);

    /**
     * One ordinary blow at the hero: rolls Dice.roll(6); damage is max(1, attack + roll - the hero's
     * defense), doubled on a 6. Prints what happened, damages the hero, and returns the damage.
     */
    public int strike(Hero hero) {
        return strike(hero, false);
    }

    /** One blow; with ignoreDefense true, the hero's armor doesn't count. For subclasses only. */
    protected int strike(Hero hero, boolean ignoreDefense) {
        int roll = Dice.roll(6);
        int defense = ignoreDefense ? 0 : hero.getDefense();
        int damage = Math.max(1, getAttack() + roll - defense);
        String end = ignoreDefense ? ", through your armor." : ".";
        if (roll == 6) {
            damage = damage * 2;
            System.out.println("The " + getName() + " rolls 6: CRITICAL! It hits you for " + damage + end);
        } else {
            System.out.println("The " + getName() + " rolls " + roll + " and hits you for " + damage + end);
        }
        hero.takeDamage(damage);
        return damage;
    }

    /** For example: Ice Bat 6/6 */
    @Override
    public String toString() {
        return getName() + " " + getHp() + "/" + getMaxHp();
    }
}
