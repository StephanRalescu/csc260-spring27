/** Armor adds to defense while equipped. */
public class Armor extends Item {
    // TODO (Part 1): a private field for the defenseBonus

    public Armor(String name, int value, int defenseBonus) {
        super("", 0);   // TODO (Part 1): pass the right arguments to Item's constructor
        // TODO (Part 1): store the defenseBonus

    }

    public int getDefenseBonus() {
        // TODO (Part 1)
        return 0;
    }

    // TODO (Part 2): override getKind() and describe(), using super.describe()
}
