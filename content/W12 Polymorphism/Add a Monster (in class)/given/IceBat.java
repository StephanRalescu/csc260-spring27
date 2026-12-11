/** A small, noisy enemy from the lecture. GIVEN CODE: an example to copy from. */
public class IceBat extends Enemy {
    public IceBat() {
        super("Ice Bat", 6, 2, 0, 1, 5);
    }

    @Override
    public void takeTurn(Hero hero) {
        System.out.println("The Ice Bat shrieks!");
        strike(hero);
    }
}
