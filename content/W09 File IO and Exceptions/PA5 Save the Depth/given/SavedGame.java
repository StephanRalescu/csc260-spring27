/** A loaded game: the hero, the depth, and which depth it is. GIVEN CODE for PA5: don't change this file. */
public class SavedGame {
    private Hero hero;
    private Depth depth;
    private int depthNumber;

    public SavedGame(Hero hero, Depth depth, int depthNumber) {
        this.hero = hero;
        this.depth = depth;
        this.depthNumber = depthNumber;
    }

    public Hero getHero() { return hero; }
    public Depth getDepth() { return depth; }
    public int getDepthNumber() { return depthNumber; }
}
