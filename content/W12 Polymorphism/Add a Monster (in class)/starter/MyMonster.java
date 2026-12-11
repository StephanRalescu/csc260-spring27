/**
 * Your monster. Rename the class AND the file to your monster's name (for example Mare and Mare.java),
 * then add one line for it to Monsters.roster().
 */
public class MyMonster extends Enemy {

    // Fields of its own, if it needs any (a turn counter, a charged flag, ...). Keep them private.

    public MyMonster() {
        super("Name", 10, 3, 1, 5, 20);     // name, HP, attack, defense, gold, XP: change these
    }

    @Override
    public void takeTurn(Hero hero) {
        // TODO: what does your monster do on its turn? Print what it does, every turn.
        strike(hero);
    }
}
