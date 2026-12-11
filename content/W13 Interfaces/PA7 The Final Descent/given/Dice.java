import java.util.Random;

/**
 * Niflheim dice. GIVEN CODE: don't change this file.
 *
 * All randomness in the game goes through Dice, so a fight can be replayed exactly:
 * the same seed always produces the same rolls.
 * The class is final (Week 12): nobody can extend it with a "LoadedDice".
 */
public final class Dice {
    private static Random rng = new Random(260);

    /** Restart the dice with a new seed. Same seed, same rolls. */
    public static void setSeed(long seed) {
        rng = new Random(seed);
    }

    /** Roll one die with the given number of sides: a number from 1 to sides. */
    public static int roll(int sides) {
        return rng.nextInt(sides) + 1;
    }
}
