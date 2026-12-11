/** A weapon adds to attack while equipped. (Week 11 Item Family key.) GIVEN CODE for PA7: don't change this file. */
public class Weapon extends Item {
    private int attackBonus;

    public Weapon(String name, int value, int attackBonus) {
        super(name, value);
        this.attackBonus = attackBonus;
    }

    public int getAttackBonus() { return attackBonus; }

    @Override
    public String getKind() {
        return "Weapon";
    }

    @Override
    public String describe() {
        return super.describe() + ", +" + attackBonus + " attack";
    }
}
