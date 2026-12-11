import java.util.Arrays;

/**
 * CSC260 Spring 2027 — PA4: DepthTester (GIVEN — don't change it)
 * Prints each actual value followed by the expected value. Run it before ExploreDepth.
 */
public class DepthTester {
    public static void main(String[] args) {
        System.out.println("==== Room ====");
        Room chest = new Room('$');
        System.out.println(chest.describe() + "   Expected: A chest glints in the ice.");
        System.out.println(chest.takeGold() + " then " + chest.takeGold() + "   Expected: 12 then 0");
        System.out.println(chest.describe() + "   Expected: An empty chest.");
        Room shrine = new Room('+');
        System.out.println(shrine.useShrine() + " then " + shrine.useShrine() + "   Expected: true then false");
        System.out.println(new Room('.').useShrine() + "   Expected: false");
        Room lair = new Room('T');
        System.out.println(lair.getEnemy().getName() + ", alive: " + lair.hasLivingEnemy() + "   Expected: Troll, alive: true");
        System.out.println("Map symbol: " + lair.mapSymbol() + "   Expected: ?");
        lair.visit();
        System.out.println("Map symbol: " + lair.mapSymbol() + "   Expected: T");
        lair.getEnemy().takeDamage(100);
        System.out.println(lair.describe() + "   Expected: The Troll's remains lie frozen in the snow.");
        System.out.println("Map symbol: " + lair.mapSymbol() + ", alive: " + lair.hasLivingEnemy() + "   Expected: ., alive: false");
        System.out.println("Empty room enemy: " + new Room('.').getEnemy() + "   Expected: null");

        System.out.println("==== Depth ====");
        String[] layout = {
            ".....",
            ".D.W.",
            "..@..",
            ".T...",
            "....>"
        };
        Depth depth = new Depth(layout);
        System.out.println("Start: " + depth.getRow() + "," + depth.getCol() + "   Expected: 2,2");
        System.out.println("Count D: " + depth.count('D') + ", count .: " + depth.count('.') + "   Expected: 1, 20");
        System.out.println("Stairs at: " + Arrays.toString(depth.find('>')) + "   Expected: [4, 4]");
        System.out.println("Find X: " + Arrays.toString(depth.find('X')) + "   Expected: null");
        System.out.println("roomAt(5, 0): " + depth.roomAt(5, 0) + "   Expected: null");
        System.out.println("Living enemies: " + depth.livingEnemies().length + "   Expected: 3");
        System.out.println("First enemy: " + depth.livingEnemies()[0].getName() + "   Expected: Draugr");
        System.out.println("move('n'): " + depth.move('n') + " -> " + depth.getRow() + "," + depth.getCol() + "   Expected: true -> 1,2");
        System.out.println("move('x'): " + depth.move('x') + "   Expected: false");
        System.out.println("move('n'): " + depth.move('n') + ", move('n'): " + depth.move('n') + "   Expected: true, false");
        System.out.println("Moves: " + depth.getMoves() + "   Expected: 2");
        depth.move('s');
        depth.move('w');
        depth.current().getEnemy().takeDamage(100);
        System.out.println("Living enemies: " + depth.livingEnemies().length + "   Expected: 2");
        System.out.println("Map:");
        System.out.println(depth.map());
        System.out.println("Expected:");
        System.out.println("? ? . ? ?\n? @ . ? ?\n? ? . ? ?\n? ? ? ? ?\n? ? ? ? ?");
    }
}
