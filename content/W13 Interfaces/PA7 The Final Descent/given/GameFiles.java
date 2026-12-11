import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Saving and loading a whole game. GIVEN CODE for PA7: don't change this file.
 * It works once your Hero (toSaveLine, fromSaveLine, equip) and Pack are written.
 *
 * NIFLHEIM-SAVE v2
 * HERO,name,hp,maxHp,attack,defense,gold,level,xp
 * WEAPON,name           (only if a weapon is equipped)
 * ARMOR,name            (only if armor is equipped)
 * ITEM,name             (one line per item in the pack, in pack order)
 * DEPTH,number,row,col,moves
 * TURNS,turns
 * VISITED,v???? x5
 */
public class GameFiles {
    public static final String HEADER = "NIFLHEIM-SAVE v2";
    public static final int DEPTHS = 3;

    /** The layout file for a depth: depth1.txt, depth2.txt, depth3.txt. */
    public static String layoutFile(int depthNumber) {
        return "depth" + depthNumber + ".txt";
    }

    /** Writes the whole game in the format above. */
    public static void save(String filename, SavedGame game) throws FileNotFoundException {
        Hero hero = game.getHero();
        Depth depth = game.getDepth();
        try (PrintWriter out = new PrintWriter(filename)) {
            out.println(HEADER);
            out.println(hero.toSaveLine());
            if (hero.getWeapon() != null) {
                out.println("WEAPON," + hero.getWeapon().getName());
            }
            if (hero.getArmor() != null) {
                out.println("ARMOR," + hero.getArmor().getName());
            }
            for (Item item : hero.getPack().getItems()) {
                out.println("ITEM," + item.getName());
            }
            out.println("DEPTH," + game.getDepthNumber() + "," + depth.getRow() + "," + depth.getCol() + "," + depth.getMoves());
            out.println("TURNS," + game.getTurns());
            for (int r = 0; r < Depth.SIZE; r++) {
                String marks = "";
                for (int c = 0; c < Depth.SIZE; c++) {
                    marks += depth.roomAt(r, c).isVisited() ? 'v' : '?';
                }
                out.println("VISITED," + marks);
            }
        }
    }

    /**
     * Loads a game written by save, rebuilding the depth from its layout file.
     * Throws FileNotFoundException if there is no save file, and IllegalArgumentException
     * (with a message for the player) if the save is damaged or its layout file is missing or damaged.
     */
    public static SavedGame load(String filename) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File(filename))) {
            if (!in.hasNextLine() || !in.nextLine().equals(HEADER)) {
                throw new IllegalArgumentException("not a Niflheim v2 save file");
            }
            if (!in.hasNextLine()) {
                throw new IllegalArgumentException("the HERO line is missing");
            }
            Hero hero = Hero.fromSaveLine(in.nextLine());

            String line = in.hasNextLine() ? in.nextLine() : "";
            if (line.startsWith("WEAPON,")) {
                Item item = Items.create(line.substring("WEAPON,".length()));
                if (!(item instanceof Weapon w)) {
                    throw new IllegalArgumentException("not a weapon: " + line);
                }
                hero.equip(w);
                line = in.hasNextLine() ? in.nextLine() : "";
            }
            if (line.startsWith("ARMOR,")) {
                Item item = Items.create(line.substring("ARMOR,".length()));
                if (!(item instanceof Armor a)) {
                    throw new IllegalArgumentException("not armor: " + line);
                }
                hero.equip(a);
                line = in.hasNextLine() ? in.nextLine() : "";
            }
            while (line.startsWith("ITEM,")) {
                if (!hero.getPack().add(Items.create(line.substring("ITEM,".length())))) {
                    throw new IllegalArgumentException("more than " + Pack.CAPACITY + " items in the pack");
                }
                line = in.hasNextLine() ? in.nextLine() : "";
            }

            int depthNumber, row, col, moves, turns;
            Scanner fields = new Scanner(line);
            fields.useDelimiter(",");
            try {
                if (!fields.next().equals("DEPTH")) {
                    throw new IllegalArgumentException("expected a DEPTH line, found: " + line);
                }
                depthNumber = fields.nextInt();
                row = fields.nextInt();
                col = fields.nextInt();
                moves = fields.nextInt();
            } catch (NoSuchElementException e) {
                throw new IllegalArgumentException("damaged DEPTH line: " + line);
            }
            if (depthNumber < 1 || depthNumber > DEPTHS) {
                throw new IllegalArgumentException("there is no depth " + depthNumber);
            }

            line = in.hasNextLine() ? in.nextLine() : "";
            if (!line.startsWith("TURNS,")) {
                throw new IllegalArgumentException("expected a TURNS line, found: " + line);
            }
            try {
                turns = Integer.parseInt(line.substring("TURNS,".length()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("damaged TURNS line: " + line);
            }
            if (turns < 0) {
                throw new IllegalArgumentException("negative turns");
            }

            boolean[][] visited = new boolean[Depth.SIZE][Depth.SIZE];
            for (int r = 0; r < Depth.SIZE; r++) {
                if (!in.hasNextLine()) {
                    throw new IllegalArgumentException("expected " + Depth.SIZE + " VISITED lines, found " + r);
                }
                line = in.nextLine();
                if (!line.startsWith("VISITED,") || line.length() != "VISITED,".length() + Depth.SIZE) {
                    throw new IllegalArgumentException("damaged VISITED line: " + line);
                }
                for (int c = 0; c < Depth.SIZE; c++) {
                    char m = line.charAt("VISITED,".length() + c);
                    if (m == 'v') {
                        visited[r][c] = true;
                    } else if (m != '?') {
                        throw new IllegalArgumentException("damaged VISITED line: " + line);
                    }
                }
            }

            String[] layout;
            try {
                layout = DepthFiles.readLayout(layoutFile(depthNumber));
            } catch (FileNotFoundException e) {
                throw new IllegalArgumentException("the layout file " + layoutFile(depthNumber) + " is missing");
            }
            Depth depth = new Depth(layout, depthNumber);
            depth.restore(row, col, moves, visited);
            return new SavedGame(hero, depth, depthNumber, turns);
        }
    }
}
