/** A shrine to Eir: heals once, never in a fight. From the Week 13 lecture. GIVEN CODE for PA7: don't change this file. */
public class Shrine implements Usable {
    private int heal;
    private boolean lit;

    public Shrine(int heal) {
        this.heal = heal;
        this.lit = true;
    }

    public boolean isLit() { return lit; }

    /** Puts the shrine out without healing anyone (loading a saved game). */
    public void extinguish() { lit = false; }

    @Override
    public boolean use(Hero hero, Enemy foe) {
        if (foe != null) {
            System.out.println("There's no time to pray: the " + foe.getName() + " is upon you.");
            return false;
        }
        if (!lit) {
            System.out.println("The shrine is dark.");
            return false;
        }
        int gained = hero.heal(heal);
        lit = false;
        System.out.println("Warmth returns to your limbs: +" + gained + " HP (" + hero.getHp() + "/" + hero.getMaxHp() + ").");
        return true;
    }
}
