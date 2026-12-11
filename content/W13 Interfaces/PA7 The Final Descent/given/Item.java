/** Anything the hero can carry: a name and a value in gold. (Week 11 Item Family key.) GIVEN CODE for PA7: don't change this file. */
public class Item {
    private String name;
    private int value;

    public Item(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String getName() { return name; }
    public int getValue() { return value; }

    /** The kind of item: "Item" here; each subclass says its own. */
    public String getKind() {
        return "Item";
    }

    /** e.g. "Iron Axe (12 gold)"; subclasses add their details. */
    public String describe() {
        return name + " (" + value + " gold)";
    }
}
