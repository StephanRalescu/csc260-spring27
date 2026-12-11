/**
 * CSC260 Spring 2027 — PA3: EnemyTester
 *
 * Name: ____________________
 *
 * Test Enemy BEFORE you run Encounter. For each check, print the actual value
 * and then the value you expect, so a mismatch is easy to spot.
 * Section 1 is done for you as a model. Write sections 2-7.
 */
public class EnemyTester {
    public static void main(String[] args) {
        // 1. The full constructor (done for you)
        Enemy captain = new Enemy("Draugr Captain", 25, 4, 3, 12, 45);
        System.out.println("Name: " + captain.getName());
        System.out.println("Expected: Draugr Captain");
        System.out.println("HP: " + captain.getHp() + "/" + captain.getMaxHp());
        System.out.println("Expected: 25/25");
        System.out.println("Gold: " + captain.getGold() + ", XP: " + captain.getXp());
        System.out.println("Expected: 12, 45");

        // 2. The four-argument constructor: create a "Training Dummy" (20 HP, attack 0, defense 1)
        //    and check that its gold and XP are both 0.

        // 3. takeDamage: on the captain, check normal damage, negative damage (ignored),
        //    and too much damage (stops at 0). Check isDefeated() before and after.

        // 4. spawn: spawn "TROLL" (capital letters) and print describe().
        //    Then spawn "dragon" and check that you get null.

        // 5. hpBar: damage the troll by 13 and check its bar is [#####-----].

        // 6. strike: call Dice.setSeed(42) (its first roll is 3), make new Hero("Astrid"),
        //    and have the troll strike her. Work out the expected damage and HP by hand first.

        // 7. The counter: check Enemy.getEnemyCount(). How many enemies have you constructed?
    }
}
