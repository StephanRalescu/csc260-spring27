import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Niflheim: the hero against a whole encounter. GIVEN CODE for PA6: don't change this file.
 * It compiles once Draugr, FrostWolf, Troll, and EnemyFactory exist.
 */
public class Skirmish {

    /** The hero hits one enemy. Returns the damage. */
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

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=== NIFLHEIM: SKIRMISH ===");
        System.out.print("Your hero's name: ");
        String name = in.nextLine();
        System.out.print("Training points for ATTACK (0-4): ");
        int points = Integer.parseInt(in.nextLine().strip());
        System.out.print("Dice seed: ");
        Dice.setSeed(Long.parseLong(in.nextLine().strip()));
        System.out.print("Encounter file: ");
        String file = in.nextLine().strip();

        ArrayList<Enemy> enemies;
        try {
            enemies = EnemyFactory.loadEncounter(file);
        } catch (FileNotFoundException e) {
            System.out.println("No such encounter file: " + file);
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Bad encounter file: " + e.getMessage());
            return;
        }

        Hero hero = new Hero(name, points);
        String names = "";
        for (Enemy e : enemies) {
            names += (names.isEmpty() ? "" : ", ") + e.getName();
        }
        System.out.println("You face: " + names);

        int gold = 0;
        int xp = 0;
        int round = 0;
        while (hero.isAlive() && !enemies.isEmpty()) {
            round++;
            System.out.println();
            System.out.println("--- Round " + round + " ---");
            System.out.println(hero.describe());
            for (Enemy e : enemies) {
                System.out.println(e.describe());
            }

            Enemy target = enemies.get(0);                // the hero attacks the first enemy in line
            heroAttacks(hero, target);
            if (target.isDefeated()) {
                System.out.println("The " + target.getName() + " falls.");
                gold += target.getGold();
                xp += target.getXp();
                enemies.remove(0);
            }

            for (Enemy e : enemies) {                     // every enemy still standing takes its turn
                if (hero.isAlive()) {
                    e.takeTurn(hero);
                }
            }
            if (hero.isAlive() && hero.getHp() <= 8 && hero.getMead() > 0) {
                System.out.println("You drink your mead and recover " + hero.drinkMead() + " HP.");
            }
        }

        System.out.println();
        if (hero.isAlive()) {
            hero.addGold(gold);
            System.out.println("*** VICTORY in " + round + " rounds! " + gold + " gold and " + xp + " XP. ***");
        } else {
            System.out.println("*** " + hero.getName() + " has fallen in round " + round + ". ***");
        }
        System.out.println(hero.describe());
    }
}
