import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;

/**
 * Automated checks of the game rules in the project brief. Run from the
 * repository root: java -cp out GameTests
 */
public class GameTests {
    private static final String CASTLE = "data/castle.txt";
    private static final String ALT = "data/castle_alt.txt";

    private static int passed;
    private static int failed;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static CastleGame load(String path) throws Exception {
        return new CastleGame(new File(path), "Tester");
    }

    /** Writes a temporary castle file with the given content. */
    private static File temp(String content) throws IOException {
        File file = File.createTempFile("castle", ".txt");
        file.deleteOnExit();
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
        return file;
    }

    /** Copy of a castle file with its MOVES record replaced. */
    private static File withMoves(String path, int moves) throws Exception {
        StringBuilder text = new StringBuilder();
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line.startsWith("MOVES") ? "MOVES, " + moves : line).append('\n');
            }
        }
        return temp(text.toString());
    }

    /** Runs commands such as "m Hall", "c T1", "u K1 Workshop", or "undo". */
    private static void run(CastleGame g, String... commands) throws InvalidActionException {
        for (int i = 0; i < commands.length; i++) {
            apply(g, commands[i]);
        }
    }

    private static void apply(CastleGame g, String command) throws InvalidActionException {
        String[] p = command.split(" ");
        if (p[0].equals("m")) {
            g.move(p[1]);
        } else if (p[0].equals("c")) {
            g.collect(p[1]);
        } else if (p[0].equals("u")) {
            g.useItem(p[1], p[2]);
        } else {
            g.undo();
        }
    }

    /** True when the action is rejected and no move is spent. */
    private static boolean rejected(CastleGame g, String command) {
        int before = g.getMoves();
        try {
            apply(g, command);
            return false;
        } catch (InvalidActionException e) {
            return g.getMoves() == before;
        }
    }

    private static final String[] TO_STUDY_KEY = {"m Hall", "m Kitchen", "c T1", "m Hall", "m Library", "m Study", "c K1",
        "m Library", "m Hall"};
    private static final String[] AFTER_UNLOCK = {"m Workshop", "c K2", "u K2 Armory", "m Armory", "c S1", "m Workshop",
        "m Hall", "m Gallery", "u S1 Exit", "m Exit"};

    private static void concat(CastleGame g, String[] first, String[] second) throws InvalidActionException {
        run(g, first);
        run(g, second);
    }

    public static void main(String[] args) throws Exception {
        CastleGame g = load(CASTLE);
        check("load: 10 rooms, 5 items, 5 missions, 25 moves, start Entrance",
                g.getRoomCount() == 10 && g.getItemCount() == 5 && g.getMissionCount() == 5
                        && g.getMoves() == 25 && g.getLocation().equals("Entrance") && g.getInventorySize() == 0);

        g = load(CASTLE);
        run(g, "m Hall");
        concat(g, new String[] {"m Kitchen", "c T1", "m Hall", "m Library", "m Study", "c K1", "m Library", "m Hall",
            "u K1 Workshop"}, AFTER_UNLOCK);
        check("shortest escape: won, 20 actions, 5 moves left, score 5, 5/5 missions",
                g.isWon() && !g.isLost() && g.getActionsUsed() == 20 && g.getMoves() == 5 && g.getScore() == 5
                        && g.getMissionsCompleted() == 5);

        g = load(CASTLE);
        run(g, "m Hall");
        concat(g, new String[] {"m Kitchen", "c T1", "m Hall", "m Library", "m Study", "c K1", "m Library", "m Hall",
            "u K1 Workshop", "undo", "u K1 Workshop"}, AFTER_UNLOCK);
        check("brief playthrough with one undo: 22 actions, 3 moves left, score 3",
                g.isWon() && g.getActionsUsed() == 22 && g.getMoves() == 3 && g.getScore() == 3);

        g = load(CASTLE);
        run(g, "m Hall");
        ByteArrayOutputStream statusOut = new ByteArrayOutputStream();
        PrintStream console = System.out;
        System.setOut(new PrintStream(statusOut));
        g.status();
        System.setOut(console);
        check("status in the Hall matches the example in the brief",
                statusOut.toString().replace("\r", "").equals("Location: Hall\nMoves remaining: 24\nInventory: empty\n"
                        + "Current mission: Collect the Torch\nConnected rooms:\n  - Entrance\n  - Kitchen\n  - Library\n"
                        + "  - Workshop [LOCKED]\n  - Gallery\n"));

        g = load(CASTLE);
        check("invalid: move to a room that is not connected", rejected(g, "m Gallery"));
        check("invalid: move to an unknown room", rejected(g, "m Nowhere"));
        run(g, "m Hall");
        check("invalid: move through a locked door", rejected(g, "m Workshop"));
        check("invalid: collect an item that is not in this room", rejected(g, "c T1"));
        check("invalid: collect an unknown item", rejected(g, "c Z9"));
        check("invalid: use an item that is not in the inventory", rejected(g, "u K2 Workshop"));
        run(g, "m Library", "m Study");
        check("invalid: collect a mission item before its mission is active", rejected(g, "c K1"));
        run(g, "m Library", "m Hall", "m Kitchen", "c T1", "m Hall");
        check("invalid: use the wrong item on a locked door", rejected(g, "u T1 Workshop"));
        check("invalid: use an item on a door that is already unlocked", rejected(g, "u T1 Kitchen"));
        check("invalid: use an item on a room that is not connected", rejected(g, "u T1 Cellar"));

        g = load(CASTLE);
        check("undo with an empty history is rejected and costs nothing", rejected(g, "undo"));

        g = load(CASTLE);
        run(g, "m Hall", "undo");
        check("undo a move: back at Entrance, and the undo costs one move",
                g.getLocation().equals("Entrance") && g.getMoves() == 23);

        g = load(CASTLE);
        run(g, "m Hall", "m Kitchen", "c T1");
        boolean completed = g.getMissionsCompleted() == 1;
        run(g, "undo");
        check("undo a collection that completed a mission: item returns and mission is active again",
                completed && g.getMissionsCompleted() == 0 && g.getInventorySize() == 0 && g.getMoves() == 21);
        run(g, "c T1");
        check("after that undo the item can be collected again", g.getMissionsCompleted() == 1);

        g = load(CASTLE);
        run(g, TO_STUDY_KEY);
        run(g, "u K1 Workshop", "undo");
        check("undo an unlock: door locks again and key returns", rejected(g, "m Workshop") && g.getInventorySize() == 2);
        run(g, "u K1 Workshop");
        check("the returned key unlocks the door again", !rejected(g, "m Workshop"));

        g = load(CASTLE);
        run(g, "m Hall", "m Kitchen", "c T1", "m Cellar", "c C1");
        run(g, "undo", "undo");
        check("undo repeats in reverse order: coin, then the move to the Cellar",
                g.getLocation().equals("Kitchen") && g.getInventorySize() == 1);

        g = new CastleGame(withMoves(CASTLE, 3), "T");
        run(g, "m Hall", "m Entrance", "m Hall");
        check("running out of moves is a loss", g.isLost() && !g.isWon() && g.getScore() == 0);
        check("after the loss no further move is accepted", rejected(g, "m Entrance"));

        g = new CastleGame(withMoves(CASTLE, 2), "T");
        run(g, "m Hall", "undo");
        check("an undo that uses the last move is a loss", g.isLost());

        g = new CastleGame(withMoves(ALT, 14), "T");
        run(g, "m Yard", "m Barn", "c A1", "m Yard", "m Tower", "m Chapel", "c Y1", "m Tower", "m Yard", "u Y1 Dungeon",
            "m Dungeon", "c D1", "m Yard", "m Outside");
        check("reaching the exit with the last move is a win with score 0", g.isWon() && g.getScore() == 0);

        g = new CastleGame(withMoves(CASTLE, 40), "T");
        run(g, "m Hall", "m Kitchen", "c T1", "m Cellar", "c C1", "m Kitchen");
        concat(g, new String[] {"m Hall", "m Library", "m Study", "c K1", "m Library", "m Hall", "u K1 Workshop"},
                AFTER_UNLOCK);
        check("each collected coin adds 10 points (23 actions of 40 left 17, plus 10)", g.isWon() && g.getScore() == 27);

        g = new CastleGame(withMoves(CASTLE, 40), "T");
        run(g, "m Hall", "m Kitchen", "c T1", "m Cellar", "c C1", "undo", "m Kitchen");
        concat(g, new String[] {"m Hall", "m Library", "m Study", "c K1", "m Library", "m Hall", "u K1 Workshop"},
                AFTER_UNLOCK);
        check("an undone coin gives no bonus (24 actions of 40 left 16)", g.isWon() && g.getScore() == 16);

        CastleGame alt = load(ALT);
        check("another castle loads: 8 rooms, 4 items, 4 missions",
                alt.getRoomCount() == 8 && alt.getItemCount() == 4 && alt.getMissionCount() == 4);
        run(alt, "m Yard");
        check("early exit is rejected until all earlier missions are completed", rejected(alt, "m Outside"));
        run(alt, "m Tower", "m Chapel");
        check("another castle: a key cannot be taken before the first mission item", rejected(alt, "c Y1"));
        run(alt, "m Tower", "m Yard", "m Barn", "c A1", "m Yard", "m Tower", "m Chapel", "c Y1", "m Tower", "m Yard",
            "u Y1 Dungeon", "m Dungeon", "c D1", "m Yard", "m Outside");
        check("another castle can be completed", alt.isWon() && alt.getMissionsCompleted() == 4);

        LeaderBoard board = new LeaderBoard();
        board.add("Sara", 3);
        board.add("Omar", 0);
        board.add("Ahmed", 5);
        board.add("Lama", 3);
        board.add("Sara", 3);
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(captured));
        board.display();
        System.setOut(original);
        String expected = "Rank Name Score\n1 Ahmed 5\n2 Lama 3\n2 Sara 3\n2 Sara 3\n5 Omar 0\n";
        check("leaderboard: highest first, ties alphabetical, shared ranks, repeated names",
                captured.toString().replace("\r", "").equals(expected));

        String[] malformed = {
            "ROOM, A\nSTART, A\nEXIT, A\nMOVES, x\nMISSION, REACH, A",
            "ROOM, A\nSTART, A\nEXIT, A\nMISSION, REACH, A",
            "ROOM, A\nSTART, B\nEXIT, A\nMOVES, 5\nMISSION, REACH, A",
            "ROOM, A\nROOM, A\nSTART, A\nEXIT, A\nMOVES, 5\nMISSION, REACH, A",
            "ROOM, A\nSTART\nEXIT, A\nMOVES, 5\nMISSION, REACH, A",
            "ROOM, A\nROOM, B\nCONNECT, A, C\nSTART, A\nEXIT, B\nMOVES, 5\nMISSION, REACH, B",
            "ROOM, A\nROOM, B\nCONNECT, A, B, K9\nSTART, A\nEXIT, B\nMOVES, 5\nMISSION, REACH, B",
            "ROOM, A\nSTART, A\nEXIT, A\nMOVES, 5\nMISSION, COLLECT, Z9\nMISSION, REACH, A",
            "ROOM, A\nSTART, A\nEXIT, A\nMOVES, 5\nMISSION, JUMP, A",
            "ROOM, A\nSTART, A\nEXIT, A\nMOVES, 5\nMISSION, REACH, B",
            "ROOM, A\nSTART, A\nEXIT, A\nMOVES, 5\nBOGUS, 1",
            "ROOM, A\nSTART, A\nEXIT, A\nMOVES, 5",
            ",\nROOM, A",
            ""
        };
        int clear = 0;
        for (int i = 0; i < malformed.length; i++) {
            try {
                new CastleGame(temp(malformed[i]), "T");
            } catch (InvalidCastleFileException e) {
                if (e.getMessage() != null && e.getMessage().length() > 0) {
                    clear++;
                }
            } catch (RuntimeException e) {
                System.out.println("crash on malformed file " + i + ": " + e);
            }
        }
        check("malformed files give a clear message and never crash (" + malformed.length + " cases)",
                clear == malformed.length);
        boolean missing = false;
        try {
            new CastleGame(new File("no/such/file.txt"), "T");
        } catch (InvalidCastleFileException e) {
            missing = true;
        }
        check("a missing castle file gives an error message", missing);

        CastleGame reordered = new CastleGame(temp("START, A\nEXIT, B\nMOVES, 5\nMISSION, REACH, B\nCONNECT, A, B\n"
                + "ROOM, A\nROOM, B\n"), "T");
        reordered.move("B");
        check("records may appear in any order", reordered.isWon());

        InputStream originalIn = System.in;
        String garbage = "x\n\n99\n1\nno/such.txt\n1\ndata/castle.txt\nTester\nabc\n0\n9\n1\n\n   \n2\n\n3\nxyz\n7\n2\n3\n";
        System.setIn(new ByteArrayInputStream(garbage.getBytes()));
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out2));
        boolean noCrash = true;
        try {
            Main.main(new String[0]);
        } catch (Throwable t) {
            noCrash = false;
        }
        System.setOut(original);
        System.setIn(originalIn);
        check("bad menu input and non-numeric input never crash the program",
                noCrash && out2.toString().contains("Invalid choice. Please enter a number from 1 to 7."));

        System.out.println(passed + " checks passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
