/**
 * A potion heals once, then is used up. (Week 11 Item Family key.)
 * TODO PA7: implement Usable. At full health nothing happens and the potion is kept (return false);
 * otherwise heal the hero, print what happened, and return true.
 */
public class Potion extends Item {
    private int heal;

    public Potion(String name, int value, int heal) {
        super(name, value);
        this.heal = heal;
    }

    public int getHeal() { return heal; }

    @Override
    public String getKind() {
        return "Potion";
    }

    @Override
    public String describe() {
        return super.describe() + ", heals " + heal + " HP";
    }
}
