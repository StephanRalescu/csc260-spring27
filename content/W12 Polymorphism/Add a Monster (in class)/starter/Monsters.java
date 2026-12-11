import java.util.ArrayList;

/** Every monster that fights in the Arena. Add your monster with ONE line, at the end of the list. */
public class Monsters {
    public static ArrayList<Enemy> roster() {
        ArrayList<Enemy> roster = new ArrayList<>();
        roster.add(new IceBat());
        roster.add(new Jotunn());
        // Add your monster here, for example:  roster.add(new Mare());
        return roster;
    }
}
