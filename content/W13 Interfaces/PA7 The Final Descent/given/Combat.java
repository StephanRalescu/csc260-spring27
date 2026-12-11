/** The hero's blow, as in every fight since PA2. GIVEN CODE for PA7: don't change this file. */
public class Combat {
    /**
     * The hero hits the enemy once: rolls Dice.roll(6); damage is max(1, the hero's attack + roll
     * - the enemy's defense), doubled on a 6. Prints what happened, damages the enemy, and returns the damage.
     */
    public static int heroAttacks(Hero hero, Enemy enemy) {
        int roll = Dice.roll(6);
        int damage = Math.max(1, hero.getAttack() + roll - enemy.getDefense());
        if (roll == 6) {
            damage *= 2;
            System.out.println("You roll 6: CRITICAL! You hit the " + enemy.getName() + " for " + damage + ".");
        } else {
            System.out.println("You roll " + roll + " and hit the " + enemy.getName() + " for " + damage + ".");
        }
        enemy.takeDamage(damage);
        return damage;
    }
}
