import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Niflheim with saving and loading. GIVEN CODE for PA5: don't change this file.
 * It compiles once DepthFiles has readLayout, saveGame, and loadGame.
 */
public class Niflheim {
    public static final String LAYOUT_FILE = "depth1.txt";
    public static final String SAVE_FILE = "niflheim.sav";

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

    /** Asks for a name and training points until they make a valid hero. */
    public static Hero createHero(Scanner in) {
        while (true) {
            System.out.print("Your hero's name: ");
            String name = in.nextLine();
            System.out.print("Training points for ATTACK (0-" + Hero.TRAINING_POINTS + "): ");
            String points = in.nextLine().strip();
            try {
                return new Hero(name, Integer.parseInt(points));
            } catch (NumberFormatException e) {            // the child first...
                System.out.println("Training points must be a number. Try again.");
            } catch (IllegalArgumentException e) {         // ...then the parent
                System.out.println("That hero can't be made: " + e.getMessage() + " Try again.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=== NIFLHEIM ===");

        String[] layout;
        try {
            layout = DepthFiles.readLayout(LAYOUT_FILE);
        } catch (FileNotFoundException e) {
            System.out.println("Can't find " + LAYOUT_FILE + ". Put it in the folder you run the game from.");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("The layout is damaged: " + e.getMessage());
            return;
        }

        Hero hero = null;
        Depth depth = null;
        System.out.print("New game or load? (new/load): ");
        if (in.nextLine().strip().equalsIgnoreCase("load")) {
            try {
                SavedGame game = DepthFiles.loadGame(SAVE_FILE, layout);
                hero = game.getHero();
                depth = game.getDepth();
                System.out.println("Welcome back, " + hero.getName() + ".");
            } catch (FileNotFoundException e) {
                System.out.println("No saved game found. Starting a new game.");
            } catch (IllegalArgumentException e) {
                System.out.println("Your save is damaged: " + e.getMessage());
                System.out.println("Starting a new game.");
            }
        }
        if (hero == null) {
            hero = createHero(in);
            depth = new Depth(layout);
        }
        System.out.print("Dice seed: ");
        Dice.setSeed(Long.parseLong(in.nextLine().strip()));
        System.out.println();
        System.out.println(depth.map());

        boolean done = false;
        while (!done && hero.isAlive()) {
            System.out.println();
            System.out.print(hero.describe() + "  Gold: " + hero.getGold() + "  > ");
            String command = in.nextLine().strip().toLowerCase();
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
            } else if (command.equals("save")) {
                try {
                    DepthFiles.saveGame(SAVE_FILE, hero, depth, 1);
                    System.out.println("Game saved.");
                } catch (FileNotFoundException e) {
                    System.out.println("Could not save: " + e.getMessage());
                }
            } else if (command.equals("quit")) {
                done = true;
            } else {
                System.out.println("Commands: n s e w map look save quit");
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
