import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * CSC260 Spring 2027 — PA6: EnemyFamiliesTester (GIVEN — don't change it)
 * Prints each actual value followed by the expected value. It writes its own encounter files.
 */
public class EnemyFamiliesTester {
    static void write(String f, String... lines) throws FileNotFoundException {
        try (PrintWriter out = new PrintWriter(f)) {
            for (String l : lines) out.println(l);
        }
    }

    static String stats(Enemy e) {
        return e.getName() + " " + e.getMaxHp() + "/" + e.getAttack() + "/" + e.getDefense() + "/" + e.getGold() + "/" + e.getXp();
    }

    static void tryLoad(String f, String expected) {
        try {
            ArrayList<Enemy> list = EnemyFactory.loadEncounter(f);
            String names = "";
            for (Enemy e : list) names += (names.isEmpty() ? "" : ", ") + e.getName();
            System.out.println(f + ": " + names + "   Expected: " + expected);
        } catch (FileNotFoundException e) {
            System.out.println(f + ": FileNotFoundException   Expected: " + expected);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + "   Expected: " + expected);
        }
    }

    public static void main(String[] args) throws FileNotFoundException {
        System.out.println("==== The three families ====");
        System.out.println(stats(new Draugr()) + "   Expected: Draugr 18/4/3/8/30");
        System.out.println(stats(new FrostWolf()) + "   Expected: Frost Wolf 12/5/1/4/25");
        System.out.println(stats(new Troll()) + "   Expected: Troll 30/6/2/15/60");
        Enemy e = new Troll();
        System.out.println("A Troll is an Enemy: " + (e instanceof Enemy) + "   Expected: true");

        System.out.println("==== takeTurn ====");
        Dice.setSeed(42);                                  // rolls 3, 5, ...
        Hero astrid = new Hero("Astrid", 2);               // defense 4
        new Draugr().takeTurn(astrid);
        System.out.println("Astrid: " + astrid.getHp() + "   Expected: 27 (one strike: 4 + 3 - 4 = 3)");
        Dice.setSeed(42);
        Hero bjorn = new Hero("Bjorn", 2);
        new FrostWolf().takeTurn(bjorn);
        System.out.println("Bjorn: " + bjorn.getHp() + "   Expected: 21 (two strikes: 4, then 5)");
        Troll troll = new Troll();
        troll.takeDamage(10);
        Dice.setSeed(42);
        Hero sigrun = new Hero("Sigrun", 2);
        troll.takeTurn(sigrun);
        System.out.println("Troll: " + troll.getHp() + ", Sigrun: " + sigrun.getHp() + "   Expected: Troll: 22, Sigrun: 25");
        Troll fresh = new Troll();
        Dice.setSeed(42);
        fresh.takeTurn(new Hero("Ulf", 2));
        System.out.println("Unhurt Troll: " + fresh.getHp() + "   Expected: 30 (and no regeneration message)");
        Dice.setSeed(42);
        Hero weak = new Hero("Weak", 2);
        weak.takeDamage(27);                               // 3 HP left
        new FrostWolf().takeTurn(weak);
        System.out.println("Weak: " + weak.getHp() + "   Expected: 0 (the wolf strikes only once: the hero fell)");

        System.out.println("==== create ====");
        System.out.println(EnemyFactory.create("  FROST wolf ").getName() + "   Expected: Frost Wolf");
        System.out.println((EnemyFactory.create("troll") instanceof Troll) + "   Expected: true");
        try {
            EnemyFactory.create("Dragon");
            System.out.println("no exception   Expected: Unknown enemy: Dragon");
        } catch (IllegalArgumentException x) {
            System.out.println(x.getMessage() + "   Expected: Unknown enemy: Dragon");
        }

        System.out.println("==== loadEncounter ====");
        write("t_good.txt", "# a test", "2 Frost Wolf", "", "  troll  ", "Draugr");
        write("t_unknown.txt", "Draugr", "# fine so far", "Ice Dragon");
        write("t_count.txt", "0 Troll");
        write("t_empty.txt", "# nothing here", "");
        tryLoad("t_good.txt", "Frost Wolf, Frost Wolf, Troll, Draugr");
        tryLoad("t_unknown.txt", "t_unknown.txt line 3: Unknown enemy: Ice Dragon");
        tryLoad("t_count.txt", "t_count.txt line 1: count must be at least 1");
        tryLoad("t_empty.txt", "t_empty.txt: no enemies");
        tryLoad("t_missing.txt", "FileNotFoundException");
    }
}
