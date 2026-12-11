/**
 * Every item in Niflheim, made from its name, and what each chest holds. GIVEN CODE for PA7: don't change this file.
 * It compiles once Potion, FireRune, and WardingRune exist (the starter has them).
 */
public class Items {
    public static final String[] NAMES = {
        "Iron Axe", "Rune Sword", "Leather Jerkin", "Chainmail",
        "Healing Mead", "Troll Blood", "Rune of Fire", "Rune of Warding"
    };

    /** The items in each depth's chests, in the order the chests appear (row by row). */
    public static final String[][] CHESTS = {
        {"Iron Axe", "Leather Jerkin"},                    // depth 1
        {"Chainmail", "Troll Blood", "Rune of Fire"},      // depth 2
        {"Rune Sword", "Rune of Warding"}                  // depth 3
    };

    /** A new item for this name (any capitalization, spaces around it ignored). Throws IllegalArgumentException for an unknown name. */
    public static Item create(String name) {
        String n = name.strip().toLowerCase();
        switch (n) {
            case "iron axe": return new Weapon("Iron Axe", 12, 2);
            case "rune sword": return new Weapon("Rune Sword", 40, 4);
            case "leather jerkin": return new Armor("Leather Jerkin", 10, 1);
            case "chainmail": return new Armor("Chainmail", 35, 3);
            case "healing mead": return new Potion("Healing Mead", 5, 10);
            case "troll blood": return new Potion("Troll Blood", 15, 20);
            case "rune of fire": return new FireRune();
            case "rune of warding": return new WardingRune();
            default: throw new IllegalArgumentException("Unknown item: " + name.strip());
        }
    }

    /** A new item for the given chest (counted from 0, row by row) on the given depth, or null if that chest has none. */
    public static Item chestItem(int depthNumber, int chestIndex) {
        if (depthNumber < 1 || depthNumber > CHESTS.length || chestIndex < 0 || chestIndex >= CHESTS[depthNumber - 1].length) {
            return null;
        }
        return create(CHESTS[depthNumber - 1][chestIndex]);
    }
}
