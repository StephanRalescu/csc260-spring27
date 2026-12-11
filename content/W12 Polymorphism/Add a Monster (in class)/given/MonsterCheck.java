import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

/**
 * Checks every monster on the roster: fresh objects, sensible stats, its own takeTurn,
 * ten turns without crashing, and a toString that starts with its name.
 * It can't check that your monster does what you meant: the Arena showcase is for that.
 * GIVEN CODE: don't change this file.
 */
public class MonsterCheck {
    private static int failures = 0;

    private static void report(boolean ok, String what) {
        System.out.println((ok ? "  ok    " : "  FAIL  ") + what);
        if (!ok) {
            failures++;
        }
    }

    public static void main(String[] args) {
        ArrayList<Enemy> roster = Monsters.roster();
        System.out.println("=== Monster check: " + roster.size() + " monsters on the roster ===");
        for (int i = 0; i < roster.size(); i++) {
            Enemy m = roster.get(i);
            System.out.println("#" + (i + 1) + " " + m.getName() + " (" + m.getClass().getName() + ")");

            report(Monsters.roster().get(i) != Monsters.roster().get(i),
                    "a new " + m.getClass().getName() + " on each call to Monsters.roster()");

            report(m.getGold() >= 0 && m.getXp() >= 0,
                    "stats: HP " + m.getMaxHp() + ", attack " + m.getAttack() + ", defense " + m.getDefense()
                    + ", gold " + m.getGold() + ", XP " + m.getXp());

            boolean ownTurn;
            try {
                m.getClass().getDeclaredMethod("takeTurn", Hero.class);   // reflection: does this class define it?
                ownTurn = true;
            } catch (NoSuchMethodException e) {
                ownTurn = false;
            }
            report(ownTurn, "declares its own takeTurn(Hero)");

            report(m.toString().startsWith(m.getName()), "toString starts with its name: " + m);

            // Ten turns against a sturdy hero (a new one whenever the last falls), with the output captured.
            Dice.setSeed(260);
            Enemy fresh = Monsters.roster().get(i);
            Hero hero = new Hero("Check", 0);
            PrintStream screen = System.out;
            ByteArrayOutputStream captured = new ByteArrayOutputStream();
            System.setOut(new PrintStream(captured));
            String problem = null;
            int silentTurns = 0;
            try {
                for (int turn = 1; turn <= 10; turn++) {
                    if (!hero.isAlive()) {
                        hero = new Hero("Check", 0);
                    }
                    int before = captured.size();
                    fresh.takeTurn(hero);
                    if (captured.size() == before) {
                        silentTurns++;
                    }
                }
            } catch (RuntimeException e) {
                problem = e.toString();
            } finally {
                System.setOut(screen);
            }
            if (problem != null) {
                report(false, "10 turns: takeTurn threw " + problem);
            } else {
                report(silentTurns == 0, "10 turns without an exception; it prints something every turn"
                        + (silentTurns == 0 ? "" : " (silent on " + silentTurns + " turns)"));
            }
        }
        System.out.println(failures == 0 ? "All checks passed." : failures + " check(s) failed.");
    }
}
