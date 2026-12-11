/** PA7: the Rune of Warding gives the hero +WARD defense until the fight ends. */
public class WardingRune extends Rune {
    public static final int WARD = 2;

    public WardingRune() {
        super("Rune of Warding", 20, "+" + WARD + " defense for the rest of the fight");
    }

    // TODO: use(Hero hero, Enemy foe). Outside a fight (no foe, or a defeated one) nothing happens (return false).
    // Otherwise ward the hero by WARD; print what happened and return true.
}
