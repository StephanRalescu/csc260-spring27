/**
 * CSC260 Spring 2027 — PA4: Room
 *
 * Name: ____________________
 *
 * Keep every header and constant EXACTLY as given: ExploreDepth and the grader use them.
 * One room of a depth. Its symbol comes from the depth's layout.
 */
public class Room {
    // ---- layout symbols ----
    public static final char START = '@';
    public static final char EMPTY = '.';
    public static final char TREASURE = '$';
    public static final char SHRINE = '+';
    public static final char STAIRS = '>';
    public static final char DRAUGR = 'D';
    public static final char WOLF = 'W';
    public static final char TROLL = 'T';

    public static final int TREASURE_GOLD = 12;
    public static final int SHRINE_HEAL = 15;

    // TODO: private fields. You need the symbol, whether the room was visited, its Enemy (or null),
    //       its gold, and whether its shrine still glows.

    public Room(char symbol) {
        // TODO
    }

    public char getSymbol() {
        // TODO
        return ' ';
    }
    public boolean isVisited() {
        // TODO
        return false;
    }
    public void visit() {
        // TODO
    }

    /** The enemy in this room, or null if there is none. A defeated enemy is still returned. */
    public Enemy getEnemy() {
        // TODO
        return null;
    }

    /** True if an enemy here is still standing. */
    public boolean hasLivingEnemy() {
        // TODO
        return false;
    }

    /** Returns the gold here and leaves the room empty of gold. */
    public int takeGold() {
        // TODO
        return 0;
    }

    /** True the first time it's called in a shrine room (the shrine heals once); false after that and elsewhere. */
    public boolean useShrine() {
        // TODO
        return false;
    }

    /** What the hero sees on entering. */
    public String describe() {
        // TODO
        return "";
    }

    /** The character for this room on the map: ? if unvisited, . once an enemy is defeated, otherwise the symbol (start shows as .). */
    public char mapSymbol() {
        // TODO
        return '?';
    }
}
