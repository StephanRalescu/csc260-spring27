import java.util.Scanner;

/**
 * Niflheim: explore the first depth. GIVEN CODE for PA4: don't change this file.
 * It compiles once your Room and Depth have every member the PA4 instructions list.
 */
public class ExploreDepth {
    public static final String[] DEPTH_1 = {
        "@.D.$",
        ".W..+",
        "..T..",
        "$...D",
        "+.W.>"
    };

    /** The hero and the enemy trade blows until one falls. Returns true if the hero won. */
    public static boolean fight(Hero hero, Enemy enemy) {
        while (hero.isAlive() && !enemy.isDefeated()) {
            int roll = Dice.roll(6);
            int damage = Math.max(1, hero.getAttack() + roll - enemy.getDefense());
            if (roll == 6) {
                damage *= 2;
                System.out.println("  You roll 6: CRITICAL! You hit the " + enemy.getName() + " for " + damage + ".");
            } else {
                System.out.println("  You roll " + roll + " and hit the " + enemy.getName() + " for " + damage + ".");
            }
            enemy.takeDamage(damage);
            if (!enemy.isDefeated()) {
                System.out.print("  ");
                enemy.strike(hero);
                if (hero.isAlive() && hero.getHp() <= 8 && hero.getMead() > 0) {
                    System.out.println("  You drink your mead and recover " + hero.drinkMead() + " HP.");
                }
            }
        }
        return hero.isAlive();
    }

    /** Whatever happens when the hero steps into a room. */
    public static void enter(Hero hero, Room room) {
        System.out.println(room.describe());
        if (room.hasLivingEnemy()) {
            Enemy enemy = room.getEnemy();
            if (fight(hero, enemy)) {
                hero.addGold(enemy.getGold());
                System.out.println("You defeat the " + enemy.getName() + " and take " + enemy.getGold() + " gold.");
            }
        } else if (room.getSymbol() == Room.TREASURE) {
            int gold = room.takeGold();
            if (gold > 0) {
                hero.addGold(gold);
                System.out.println("You take " + gold + " gold.");
            }
        } else if (room.getSymbol() == Room.SHRINE && room.useShrine()) {
            hero.heal(Room.SHRINE_HEAL);
            System.out.println("Warmth returns to your limbs. (" + hero.getHp() + "/" + hero.getMaxHp() + " HP)");
        }
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=== NIFLHEIM: THE FIRST DEPTH ===");
        System.out.print("Your hero's name: ");
        String name = in.nextLine().strip();
        System.out.print("Training points for ATTACK (0-" + Hero.TRAINING_POINTS + "): ");
        int points = in.nextInt();
        if (points < 0 || points > Hero.TRAINING_POINTS) {
            System.out.println("Training points must be 0-" + Hero.TRAINING_POINTS + ". Using 2.");
            points = 2;
        }
        System.out.print("Dice seed: ");
        Dice.setSeed(in.nextInt());

        Hero hero = new Hero(name, points);
        Depth depth = new Depth(DEPTH_1);
        System.out.println();
        System.out.println(depth.map());
        System.out.println("Enemies on this depth: " + depth.livingEnemies().length);

        boolean done = false;
        while (!done && hero.isAlive()) {
            System.out.println();
            System.out.print(hero.describe() + "  Gold: " + hero.getGold() + "  > ");
            String command = in.next().toLowerCase();
            if (command.equals("n") || command.equals("s") || command.equals("e") || command.equals("w")) {
                if (depth.move(command.charAt(0))) {
                    enter(hero, depth.current());
                    if (depth.current().getSymbol() == Room.STAIRS && hero.isAlive()) {
                        done = true;
                    }
                } else {
                    System.out.println("A wall of ice blocks your way.");
                }
            } else if (command.equals("map")) {
                System.out.println(depth.map());
            } else if (command.equals("look")) {
                System.out.println(depth.current().describe());
                System.out.println("Enemies left: " + depth.livingEnemies().length);
                int[] stairs = depth.find(Room.STAIRS);
                if (depth.roomAt(stairs[0], stairs[1]).isVisited()) {
                    System.out.println("You know where the stairs are.");
                }
            } else if (command.equals("quit")) {
                done = true;
            } else {
                System.out.println("Commands: n s e w map look quit");
            }
        }

        System.out.println();
        if (!hero.isAlive()) {
            System.out.println("*** " + hero.getName() + " has fallen in Niflheim. ***");
        } else if (depth.current().getSymbol() == Room.STAIRS) {
            System.out.println("*** " + hero.getName() + " descends to depth 2 after " + depth.getMoves()
                    + " moves, with " + hero.getGold() + " gold. ***");
        } else {
            System.out.println("You leave Niflheim for now.");
        }
        System.out.println(depth.map());
    }
}
