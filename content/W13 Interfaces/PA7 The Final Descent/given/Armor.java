/** Armor adds to defense while equipped. (Week 11 Item Family key.) GIVEN CODE for PA7: don't change this file. */
public class Armor extends Item {
    private int defenseBonus;

    public Armor(String name, int value, int defenseBonus) {
        super(name, value);
        this.defenseBonus = defenseBonus;
    }

    public int getDefenseBonus() { return defenseBonus; }

    @Override
    public String getKind() {
        return "Armor";
    }

    @Override
    public String describe() {
        return super.describe() + ", +" + defenseBonus + " defense";
    }
}
