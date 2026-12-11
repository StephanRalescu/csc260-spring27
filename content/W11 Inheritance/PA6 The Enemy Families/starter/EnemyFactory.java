import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * CSC260 Spring 2027 — PA6: EnemyFactory. Makes enemies from their names, and encounters from files.
 * Name: ____________________
 * Keep both headers EXACTLY as given; every exception message must match the instructions.
 */
public class EnemyFactory {

    /** A new Draugr, Frost Wolf, or Troll for this name (any capitalization, spaces around it ignored). */
    public static Enemy create(String name) {
        return null; // TODO
    }

    /**
     * Reads an encounter file: one enemy per line, optionally preceded by a count ("2 Frost Wolf").
     * Blank lines and lines starting with # are skipped.
     */
    public static ArrayList<Enemy> loadEncounter(String filename) throws FileNotFoundException {
        return new ArrayList<>(); // TODO
    }
}
