/**
 * The boss of depth 3, from the lecture: every third turn it breathes frost, a blow that
 * ignores the hero's defense. GIVEN CODE: an example to copy from.
 */
public class Jotunn extends Enemy {
    private int turns;          // its own state: how many turns it has taken

    public Jotunn() {
        super("Jotunn", 60, 8, 4, 100, 300);
        turns = 0;
    }

    @Override
    public void takeTurn(Hero hero) {
        turns++;
        if (turns % 3 == 0) {
            System.out.println("The Jotunn draws a freezing breath...");
            strike(hero, true);                 // the protected helper in Enemy
        } else {
            strike(hero);
        }
    }
}
