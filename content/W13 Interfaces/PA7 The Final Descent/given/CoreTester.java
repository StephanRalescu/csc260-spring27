import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * PA7: checks some of the fixed core (Pack, Hero, the Usable items). GIVEN CODE: don't change it.
 * Each line says ok or DIFF. The grader runs more checks than these, so test your own code too.
 */
public class CoreTester {
    private static int diffs = 0;
    private static PrintStream screen = System.out;

    interface Check { Object run() throws Exception; }

    private static void check(String label, Object expected, Check c) {
        Object actual;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));      // hide what the code prints
        try {
            actual = c.run();
        } catch (Throwable t) {
            actual = "threw " + t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
        } finally {
            System.setOut(screen);
        }
        if (String.valueOf(actual).equals(String.valueOf(expected))) {
            System.out.println("  ok    " + label);
        } else {
            System.out.println("  DIFF  " + label + "\n          got:      " + actual + "\n          expected: " + expected);
            diffs++;
        }
    }

    public static void main(String[] args) {
        System.out.println("==== Pack ====");
        check("add, find, size", "true Iron Axe 1", () -> {
            Pack p = new Pack(); boolean added = p.add(Items.create("Iron Axe")); return added + " " + p.find("iron axe").getName() + " " + p.size(); });
        check("a full pack", "true false 8", () -> {
            Pack p = new Pack();
            for (int i = 0; i < Pack.CAPACITY; i++) { p.add(Items.create("Healing Mead")); }
            return p.isFull() + " " + p.add(Items.create("Troll Blood")) + " " + p.size(); });
        check("describe", "1. [Weapon] Iron Axe (12 gold), +2 attack\n2. [Potion] Troll Blood (15 gold), heals 20 HP", () -> {
            Pack p = new Pack(); p.add(Items.create("Iron Axe")); p.add(Items.create("Troll Blood")); return p.describe(); });

        System.out.println("==== Hero ====");
        check("100 XP: level 2", "1 2 35/35 attack 8", () -> {
            Hero h = new Hero("Astrid"); int gained = h.gainXp(100);
            return gained + " " + h.getLevel() + " " + h.getHp() + "/" + h.getMaxHp() + " attack " + h.getAttack(); });
        check("equip an axe, then a sword", "null Iron Axe attack 11", () -> {
            Hero h = new Hero("Astrid"); Weapon first = h.equip((Weapon) Items.create("Iron Axe"));
            Weapon second = h.equip((Weapon) Items.create("Rune Sword"));
            return first + " " + second.getName() + " attack " + h.getAttack(); });
        check("a ward lasts until the fight ends", "6 4", () -> {
            Hero h = new Hero("Astrid"); h.ward(2); int during = h.getDefense(); h.endFight(); return during + " " + h.getDefense(); });
        check("toSaveLine", "HERO,Astrid,25,35,7,4,58,2,120", () -> {
            Hero h = new Hero("Astrid"); h.gainXp(120); h.takeDamage(10); h.addGold(48);
            h.equip((Weapon) Items.create("Iron Axe")); return h.toSaveLine(); });

        System.out.println("==== Usable items ====");
        check("a Healing Mead heals 10", "true 28", () -> {
            Hero h = new Hero("Astrid"); h.takeDamage(12); return ((Usable) (Object) Items.create("Healing Mead")).use(h, null) + " " + h.getHp(); });
        check("Rune of Fire burns a Troll", "true 22", () -> {
            Troll t = new Troll(); return ((Usable) (Object) new FireRune()).use(new Hero("Astrid"), t) + " " + t.getHp(); });
        check("Rune of Warding needs a fight", "false", () -> ((Usable) (Object) new WardingRune()).use(new Hero("Astrid"), null));

        System.out.println("==== The given GameFiles, with your Hero and Pack ====");
        check("save, then load", "Astrid L2 Iron Axe [Healing Mead, Rune of Fire] depth 1 (0,2) 7 turns", () -> {
            Hero h = new Hero("Astrid"); h.gainXp(120);
            h.equip((Weapon) Items.create("Iron Axe")); h.getPack().add(Items.create("Rune of Fire"));
            Depth d = new Depth(DepthFiles.readLayout("depth1.txt"), 1); d.move('e'); d.move('e');
            GameFiles.save("coretester.sav", new SavedGame(h, d, 1, 7));
            SavedGame g = GameFiles.load("coretester.sav");
            Hero b = g.getHero();
            String items = "";
            for (Item it : b.getPack().getItems()) { items += (items.isEmpty() ? "" : ", ") + it.getName(); }
            return b.getName() + " L" + b.getLevel() + " " + (b.getWeapon() == null ? "no weapon" : b.getWeapon().getName()) + " [" + items + "] depth "
                    + g.getDepthNumber() + " (" + g.getDepth().getRow() + "," + g.getDepth().getCol() + ") " + g.getTurns() + " turns"; });

        new java.io.File("coretester.sav").delete();
        System.out.println(diffs == 0 ? "Every check matches. (The grader runs more.)" : diffs + " check(s) differ.");
    }
}
