/** A whole game in progress: the hero, the depth, which depth it is, and the turns taken so far. GIVEN CODE for PA7: don't change this file. */
public class SavedGame {
    private Hero hero;
    private Depth depth;
    private int depthNumber;
    private int turns;

    public SavedGame(Hero hero, Depth depth, int depthNumber, int turns) {
        this.hero = hero;
        this.depth = depth;
        this.depthNumber = depthNumber;
        this.turns = turns;
    }

    public Hero getHero() { return hero; }
    public Depth getDepth() { return depth; }
    public int getDepthNumber() { return depthNumber; }
    public int getTurns() { return turns; }
}
