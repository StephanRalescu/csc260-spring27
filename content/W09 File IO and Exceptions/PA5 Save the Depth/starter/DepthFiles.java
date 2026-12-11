import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * CSC260 Spring 2027 — PA5: DepthFiles
 * Reading depth layouts from files, and saving and loading a game in progress.
 *
 * Name: ____________________
 *
 * Keep every header and constant EXACTLY as given: Niflheim and the grader call them.
 * Every exception message must match the PA5 instructions exactly.
 */
public class DepthFiles {
    public static final String HEADER = "NIFLHEIM-SAVE v1";
    public static final String SYMBOLS = "@.$+>DWT";

    /**
     * Reads a layout: exactly Depth.SIZE lines of Depth.SIZE symbols from SYMBOLS, with exactly one '@'.
     * Throws FileNotFoundException if the file is missing, and IllegalArgumentException
     * (with the file name, and the line number where there is one) if the layout is wrong.
     */
    public static String[] readLayout(String filename) throws FileNotFoundException {
        return null; // TODO
    }

    /**
     * Writes the save file: the header, the hero's save line, a DEPTH line
     * (depth number, row, column, moves), and one VISITED line per row ('v' visited, '?' not).
     */
    public static void saveGame(String filename, Hero hero, Depth depth, int depthNumber) throws FileNotFoundException {
        // TODO
    }

    /**
     * Loads a save written by saveGame, rebuilding the depth from layout.
     * Throws FileNotFoundException if there is no save, and IllegalArgumentException if it is damaged.
     */
    public static SavedGame loadGame(String filename, String[] layout) throws FileNotFoundException {
        return null; // TODO
    }
}
