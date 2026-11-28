import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * The console interface of Escape the Castle.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.println("===== ESCAPE THE CASTLE =====");
            System.out.println("1. Start a new game");
            System.out.println("2. View leaderboard");
            System.out.println("3. Exit program");
            System.out.print("Choice> ");
            String choice = read(in);
            if (choice == null || "3".equals(choice)) {
                return;
            } else if ("1".equals(choice)) {
                startGame(in);
            } else if ("2".equals(choice)) {
                CastleGame.displayLeaderboard();
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    /** Reads one trimmed line, or returns null at the end of the input. */
    private static String read(BufferedReader in) throws IOException {
        String line = in.readLine();
        return line == null ? null : line.trim();
    }

    private static String readOrEmpty(BufferedReader in) throws IOException {
        String line = read(in);
        return line == null ? "" : line;
    }

    private static void startGame(BufferedReader in) throws IOException {
        System.out.print("Enter castle file> ");
        String path = read(in);
        if (path == null) {
            return;
        }
        CastleGame game;
        try {
            game = new CastleGame(new File(path), null);
        } catch (InvalidCastleFileException e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.println("Castle loaded successfully: " + game.getRoomCount() + " rooms, "
                + game.getItemCount() + " items, " + game.getMissionCount() + " missions.");
        System.out.print("Enter player name> ");
        String name = read(in);
        if (name == null) {
            return;
        }
        game.setPlayer(name);
        play(game, in);
    }

    private static void play(CastleGame game, BufferedReader in) throws IOException {
        while (!game.isWon() && !game.isLost()) {
            game.status();
            System.out.println("Choose an action:");
            System.out.println("  1. Move to a connected room");
            System.out.println("  2. Collect an item in this room");
            System.out.println("  3. Use an item to unlock a connected door");
            System.out.println("  4. Undo the last successful action");
            System.out.println("  5. View inventory");
            System.out.println("  6. View mission progress");
            System.out.println("  7. Quit this game");
            System.out.print("Choose an action> ");
            String choice = read(in);
            if (choice == null || "7".equals(choice)) {
                return;
            }
            try {
                handle(game, choice, in);
            } catch (InvalidActionException e) {
                System.out.println(e.getMessage());
            }
        }
        if (game.isWon()) {
            System.out.println("Congratulations! You escaped the castle.");
            System.out.println("Missions completed: " + game.getMissionsCompleted() + "/" + game.getMissionCount());
            System.out.println("Actions used: " + game.getActionsUsed());
            System.out.println("Moves remaining: " + game.getMoves());
            System.out.println("Score: " + game.getScore());
            CastleGame.addScore(game.getPlayer(), game.getScore());
        } else {
            System.out.println("You ran out of moves. Game over.");
        }
    }

    private static void handle(CastleGame game, String choice, BufferedReader in)
            throws IOException, InvalidActionException {
        if ("1".equals(choice)) {
            System.out.print("Move to> ");
            game.move(readOrEmpty(in));
        } else if ("2".equals(choice)) {
            System.out.print("Item ID> ");
            game.collect(readOrEmpty(in));
        } else if ("3".equals(choice)) {
            System.out.print("Use item> ");
            String id = readOrEmpty(in);
            System.out.print("Door to> ");
            game.useItem(id, readOrEmpty(in));
        } else if ("4".equals(choice)) {
            game.undo();
        } else if ("5".equals(choice)) {
            game.showInventory();
        } else if ("6".equals(choice)) {
            game.showMissions();
        } else {
            System.out.println("Invalid choice. Please enter a number from 1 to 7.");
        }
    }
}
