/** Something the hero can use: a potion, a rune, a shrine... From the Week 13 lecture. GIVEN CODE for PA7: don't change this file. */
public interface Usable {
    /**
     * Uses this on the hero. foe is the enemy the hero is fighting, or null outside a fight.
     * Prints what happens. Returns true if this was used up, false if nothing happened
     * or it can be used again.
     */
    boolean use(Hero hero, Enemy foe);
}
