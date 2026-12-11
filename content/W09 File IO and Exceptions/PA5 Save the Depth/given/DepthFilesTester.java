import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Arrays;

/**
 * CSC260 Spring 2027 — PA5: DepthFilesTester (GIVEN — don't change it)
 * Writes good and damaged test files, then checks DepthFiles against them.
 * Run it from the folder that contains depth1.txt.
 */
public class DepthFilesTester {
    static void write(String filename, String... lines) throws FileNotFoundException {
        try (PrintWriter out = new PrintWriter(filename)) {
            for (String line : lines) {
                out.println(line);
            }
        }
    }

    static void tryLayout(String filename, String expected) {
        try {
            DepthFiles.readLayout(filename);
            System.out.println(filename + ": no exception   Expected: " + expected);
        } catch (FileNotFoundException e) {
            System.out.println(filename + ": FileNotFoundException   Expected: " + expected);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + "   Expected: " + expected);
        }
    }

    static void tryLoad(String filename, String[] layout, String expected) {
        try {
            DepthFiles.loadGame(filename, layout);
            System.out.println(filename + ": no exception   Expected: " + expected);
        } catch (FileNotFoundException e) {
            System.out.println(filename + ": FileNotFoundException   Expected: " + expected);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + "   Expected: " + expected);
        }
    }

    public static void main(String[] args) throws FileNotFoundException {
        System.out.println("==== readLayout ====");
        String[] layout = DepthFiles.readLayout("depth1.txt");
        System.out.println(Arrays.toString(layout));
        System.out.println("Expected: [@.D.$, .W..+, ..T.., $...D, +.W.>]");
        write("bad_short.txt", "@.D.$", ".W..+", "..T.", "$...D", "+.W.>");
        write("bad_symbol.txt", "@.D.$", ".W..X", "..T..", "$...D", "+.W.>");
        write("bad_rows.txt", "@.D.$", ".W..+", "..T..", "$...D");
        write("bad_extra.txt", "@.D.$", ".W..+", "..T..", "$...D", "+.W.>", ".....");
        write("bad_starts.txt", "@.D.$", ".W..+", "..T..", "$...D", "+.W.@");
        tryLayout("bad_short.txt", "bad_short.txt line 3: expected 5 symbols, found 4");
        tryLayout("bad_symbol.txt", "bad_symbol.txt line 2: unknown symbol 'X'");
        tryLayout("bad_rows.txt", "bad_rows.txt: expected 5 rows, found 4");
        tryLayout("bad_extra.txt", "bad_extra.txt: more than 5 rows");
        tryLayout("bad_starts.txt", "bad_starts.txt: expected exactly one start '@', found 2");
        tryLayout("no_such_layout.txt", "FileNotFoundException");

        System.out.println("==== saveGame ====");
        Hero hero = new Hero("Astrid", 3);
        hero.takeDamage(4);
        Depth depth = new Depth(layout);
        depth.move('s');
        depth.move('s');
        depth.move('s');
        DepthFiles.saveGame("test.sav", hero, depth, 1);
        try (java.util.Scanner in = new java.util.Scanner(new java.io.File("test.sav"))) {
            while (in.hasNextLine()) {
                System.out.println(in.nextLine());
            }
        }
        System.out.println("Expected:");
        System.out.println("NIFLHEIM-SAVE v1\nHERO,Astrid,26,30,8,3,10,1\nDEPTH,1,3,0,3\nVISITED,v????\nVISITED,v????\nVISITED,v????\nVISITED,v????\nVISITED,?????");

        System.out.println("==== loadGame ====");
        SavedGame game = DepthFiles.loadGame("test.sav", layout);
        System.out.println(game.getHero().toSaveLine() + "   Expected: HERO,Astrid,26,30,8,3,10,1");
        Depth loaded = game.getDepth();
        System.out.println("Position " + loaded.getRow() + "," + loaded.getCol() + ", moves " + loaded.getMoves()
                + ", depth " + game.getDepthNumber() + "   Expected: Position 3,0, moves 3, depth 1");
        System.out.println("Treasure at (3,0) left: " + loaded.current().takeGold() + "   Expected: 0");
        System.out.println("Living enemies: " + loaded.livingEnemies().length + "   Expected: 5");
        System.out.println(loaded.map());
        System.out.println("Expected:\n. ? ? ? ?\n. ? ? ? ?\n. ? ? ? ?\n@ ? ? ? ?\n? ? ? ? ?");

        System.out.println("==== damaged saves ====");
        String hero1 = "HERO,Astrid,26,30,8,3,10,1";
        String[] map = {"VISITED,v????", "VISITED,v????", "VISITED,?????", "VISITED,?????", "VISITED,?????"};
        write("bad_header.sav", "NIFLHEIM-SAVE v0", hero1, "DEPTH,1,1,0,1", map[0], map[1], map[2], map[3], map[4]);
        write("bad_hero.sav", "NIFLHEIM-SAVE v1", "HERO,Astrid,lots,30,8,3,10,1", "DEPTH,1,1,0,1", map[0], map[1], map[2], map[3], map[4]);
        write("bad_depth.sav", "NIFLHEIM-SAVE v1", hero1, "DEPTH,1,one,0,1", map[0], map[1], map[2], map[3], map[4]);
        write("bad_count.sav", "NIFLHEIM-SAVE v1", hero1, "DEPTH,1,1,0,1", map[0], map[1], map[2], map[3]);
        write("bad_marks.sav", "NIFLHEIM-SAVE v1", hero1, "DEPTH,1,1,0,1", map[0], "VISITED,vx???", map[2], map[3], map[4]);
        write("bad_where.sav", "NIFLHEIM-SAVE v1", hero1, "DEPTH,1,4,4,1", map[0], map[1], map[2], map[3], map[4]);
        tryLoad("bad_header.sav", layout, "not a Niflheim save file");
        tryLoad("bad_hero.sav", layout, "Damaged HERO line: HERO,Astrid,lots,30,8,3,10,1");
        tryLoad("bad_depth.sav", layout, "damaged DEPTH line: DEPTH,1,one,0,1");
        tryLoad("bad_count.sav", layout, "expected 5 VISITED lines, found 4");
        tryLoad("bad_marks.sav", layout, "damaged VISITED line: VISITED,vx???");
        tryLoad("bad_where.sav", layout, "the hero stands in a room that was never visited");
        tryLoad("no_such_save.sav", layout, "FileNotFoundException");
    }
}
