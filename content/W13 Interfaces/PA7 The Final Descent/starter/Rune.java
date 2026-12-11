/**
 * A rune has one effect when cast, then is used up. (Week 11 Item Family key.)
 * TODO PA7: make Rune abstract and have it implement Usable, without writing use here:
 * each kind of rune (FireRune, WardingRune) writes its own.
 */
public class Rune extends Item {
    private String effect;

    public Rune(String name, int value, String effect) {
        super(name, value);
        this.effect = effect;
    }

    public String getEffect() { return effect; }

    @Override
    public String getKind() {
        return "Rune";
    }

    @Override
    public String describe() {
        return super.describe() + ", " + effect;
    }
}
