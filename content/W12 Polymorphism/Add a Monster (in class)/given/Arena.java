import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

/**
 * Niflheim's arena: a new hero against each monster on the roster, one at a time.
 * Arena never asks what kind of monster it is fighting; it only calls takeTurn.
 * GIVEN CODE: don't change this file.
 */
public class Arena {
    public static final int FIGHTS = 20;        // fights per monster, with seeds 1 to 20
    public static final int MAX_ROUNDS = 50;    // a fight still going after this is a loss
    public static final long SHOWCASE_SEED = 10;

    /** The hero hits the monster. */
    public static void heroAttacks(Hero hero, Enemy enemy) {
        int roll = Dice.roll(6);
        int damage = Math.max(1, hero.getAttack() + roll - enemy.getDefense());
        if (roll == 6) {
            damage *= 2;
            System.out.println("You roll 6: CRITICAL! You hit the " + enemy.getName() + " for " + damage + ".");
        } else {
            System.out.println("You roll " + roll + " and hit the " + enemy.getName() + " for " + damage + ".");
        }
        enemy.takeDamage(damage);
    }

    /** One fight: a new hero (2 points attack, 2 defense) against the monster. Returns true if the hero wins. */
    public static boolean fight(Enemy monster, long seed) {
        Dice.setSeed(seed);
        Hero hero = new Hero("Sigrun");
        System.out.println("Sigrun faces the " + monster + ".");
        int round = 0;
        while (hero.isAlive() && monster.isAlive() && round < MAX_ROUNDS) {
            round++;
            System.out.println("-- Round " + round + ": " + hero.getHp() + " HP vs " + monster);
            heroAttacks(hero, monster);
            if (monster.isDefeated()) {
                System.out.println("The " + monster.getName() + " falls.");
            } else {
                monster.takeTurn(hero);                         // polymorphism: each monster its own way
                if (hero.isAlive() && hero.getHp() <= 8 && hero.getMead() > 0) {
                    System.out.println("You drink your mead and recover " + hero.drinkMead() + " HP.");
                }
            }
        }
        boolean won = hero.isAlive() && monster.isDefeated();
        if (won) {
            System.out.println("Victory in " + round + (round == 1 ? " round" : " rounds") + ", with " + hero.getHp() + " HP left.");
        } else if (!hero.isAlive()) {
            System.out.println("Sigrun has fallen in round " + round + ".");
        } else {
            System.out.println("Still fighting after " + MAX_ROUNDS + " rounds: that counts as a loss.");
        }
        return won;
    }

    /** Runs one fight with nothing printed: System.out goes nowhere until it ends. */
    public static boolean quietFight(Enemy monster, long seed) {
        PrintStream screen = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            return fight(monster, seed);
        } finally {
            System.setOut(screen);
        }
    }

    public static void main(String[] args) {
        ArrayList<Enemy> roster = Monsters.roster();
        System.out.println("=== NIFLHEIM ARENA: a new hero against each monster, " + FIGHTS + " fights each ===");
        System.out.printf("%-3s %-22s %4s %4s %4s   %s%n", "#", "Monster", "HP", "ATK", "DEF", "Hero wins");
        for (int i = 0; i < roster.size(); i++) {
            Enemy m = roster.get(i);
            int wins = 0;
            for (long seed = 1; seed <= FIGHTS; seed++) {
                Enemy fresh = Monsters.roster().get(i);         // a brand-new monster for every fight
                if (quietFight(fresh, seed)) {
                    wins++;
                }
            }
            System.out.printf("%-3d %-22s %4d %4d %4d   %2d/%d%n", i + 1, m.getName(), m.getMaxHp(),
                    m.getAttack(), m.getDefense(), wins, FIGHTS);
        }
        int last = roster.size() - 1;
        System.out.println();
        System.out.println("=== Showcase: monster #" + (last + 1) + ", seed " + SHOWCASE_SEED + " ===");
        fight(Monsters.roster().get(last), SHOWCASE_SEED);
    }
}
