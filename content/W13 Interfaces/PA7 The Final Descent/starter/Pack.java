import java.util.ArrayList;

/** PA7: the hero's pack, holding at most CAPACITY items. Write every method marked TODO. */
public class Pack {
    public static final int CAPACITY = 8;

    private ArrayList<Item> items;

    public Pack() {
        items = new ArrayList<>();
    }

    public int size() {
        return 0;     // TODO
    }
    public boolean isEmpty() {
        return true;  // TODO
    }
    public boolean isFull() {
        return false; // TODO
    }

    /** Adds the item and returns true, or returns false (changing nothing) if the pack is full or item is null. */
    public boolean add(Item item) {
        return false; // TODO
    }

    /** The first item with this name, ignoring capitals and spaces around it, or null if there is none. */
    public Item find(String name) {
        return null;  // TODO
    }

    /** Removes this item (this very object) and returns true, or returns false if it isn't in the pack. */
    public boolean remove(Item item) {
        return false; // TODO: compare with ==, not equals
    }

    /** The items in the order they were added, in a new list. */
    public ArrayList<Item> getItems() {
        return new ArrayList<>();   // TODO: a copy, not the pack's own list
    }

    /** The total value of everything in the pack. */
    public int totalValue() {
        return 0;     // TODO
    }

    /** One line per item, numbered from 1, like "1. [Weapon] Iron Axe (12 gold), +2 attack"; "(empty)" for an empty pack. */
    public String describe() {
        return "";    // TODO
    }
}
