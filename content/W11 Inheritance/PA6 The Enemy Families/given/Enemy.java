/**
 * An enemy: a Character that carries gold and XP and strikes the hero (Week 11).
 * Subclasses change how an enemy takes its turn by overriding takeTurn.
 * GIVEN CODE for PA6: don't change this file.
 */
public class Enemy extends Character {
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

    /**
     * One blow at the hero: rolls Dice.roll(6); damage is max(1, attack + roll - the hero's defense),
     * doubled on a 6. Prints what happened, damages the hero, and returns the damage.
     */
    public int strike(Hero hero) {
        int roll = Dice.roll(6);
        int damage = Math.max(1, getAttack() + roll - hero.getDefense());
        if (roll == 6) {
            damage = damage * 2;
            System.out.println("The " + getName() + " rolls 6: CRITICAL! It hits you for " + damage + ".");
        } else {
            System.out.println("The " + getName() + " rolls " + roll + " and hits you for " + damage + ".");
        }
        hero.takeDamage(damage);
        return damage;
    }

    /** What this enemy does on its turn. An ordinary enemy strikes once. Subclasses override this. */
    public void takeTurn(Hero hero) {
        strike(hero);
    }
}
