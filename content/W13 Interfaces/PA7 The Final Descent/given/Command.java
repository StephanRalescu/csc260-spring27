/**
 * One typed command, taken apart and checked: the Week 10 live-coding Command class.
 * GIVEN CODE for PA7 (you may extend it for your own feature).
 */
public class Command {
    public static final String[] VERBS = {"n", "s", "e", "w", "look", "map", "attack", "use", "equip", "inv", "stats", "save", "load", "help", "quit"};
    public static final String[] NEEDS_OBJECT = {"use", "equip"};
    public static final String[][] SYNONYMS = {
        {"north", "n"}, {"south", "s"}, {"east", "e"}, {"west", "w"},
        {"i", "inv"}, {"inventory", "inv"}, {"q", "quit"}, {"l", "look"}, {"fight", "attack"}
    };

    private String typed;
    private String verb;
    private String object;

    public Command(String typed) {
        this.typed = typed.strip();
        String line = this.typed.toLowerCase();
        if (line.startsWith("go ")) {                  // "go north" means "north"
            line = line.substring(3).strip();
        }
        int space = line.indexOf(' ');
        if (space == -1) {
            verb = line;
            object = "";
        } else {
            verb = line.substring(0, space);
            object = line.substring(space + 1).strip();
        }
        for (String[] pair : SYNONYMS) {               // a 2D array as a lookup table
            if (pair[0].equals(verb)) {
                verb = pair[1];
            }
        }
    }

    public String getVerb() { return verb; }
    public String getObject() { return object; }

    private static boolean contains(String[] list, String word) {
        for (String w : list) {
            if (w.equals(word)) {
                return true;
            }
        }
        return false;
    }

    public boolean isValid() {
        return getProblem().isEmpty();
    }

    /** Why the command can't be carried out, or "" if it can. */
    public String getProblem() {
        if (verb.isEmpty()) {
            return "Type a command. (help lists them.)";
        }
        if (!contains(VERBS, verb)) {
            return "I don't know how to \"" + verb + "\". (help lists the commands.)";
        }
        if (contains(NEEDS_OBJECT, verb) && object.isEmpty()) {
            return verb + " what?";
        }
        if (!contains(NEEDS_OBJECT, verb) && !object.isEmpty()) {
            return "Just \"" + verb + "\" is enough.";
        }
        return "";
    }

    public boolean isMove() {
        return verb.equals("n") || verb.equals("s") || verb.equals("e") || verb.equals("w");
    }

    /** 'n', 's', 'e', or 'w'. Only meaningful when isMove() is true. */
    public char getDirection() {
        return verb.charAt(0);
    }
}
