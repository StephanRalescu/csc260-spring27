/** A weapon adds to attack while equipped. */
public class Weapon extends Item {
    // TODO (Part 1): a private field for the attackBonus

    public Weapon(String name, int value, int attackBonus) {
        super("", 0);   // TODO (Part 1): pass the right arguments to Item's constructor
        // TODO (Part 1): store the attackBonus

    }

    public int getAttackBonus() {
        // TODO (Part 1)
        return 0;
    }

    // TODO (Part 2): override getKind() and describe(), using super.describe()
}
