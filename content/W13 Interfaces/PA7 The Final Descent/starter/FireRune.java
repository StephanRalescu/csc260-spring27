/** PA7: the Rune of Fire burns the foe for DAMAGE. */
public class FireRune extends Rune {
    public static final int DAMAGE = 8;

    public FireRune() {
        super("Rune of Fire", 20, DAMAGE + " damage to one enemy");
    }

    // TODO: use(Hero hero, Enemy foe). With no foe, or a defeated one, nothing happens (return false).
    // Otherwise the foe takes DAMAGE; print what happened and return true.
}
