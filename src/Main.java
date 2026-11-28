import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * The console interface of Escape the Castle.
 */
public class Main {
    private static final LeaderBoard LEADERBOARD = new LeaderBoard();

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.println("===== ESCAPE THE CASTLE =====");
            System.out.println("1. Start a new game");
            System.out.println("2. View leaderboard");
            System.out.println("3. Exit program");
            String choice = in.readLine();
            if (choice == null || "3".equals(choice)) {
                return;
            } else if ("1".equals(choice)) {
                startGame(in);
            } else if ("2".equals(choice)) {
                LEADERBOARD.display();
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private static void startGame(BufferedReader in) throws IOException {
        System.out.print("Enter castle file> ");
        String path = in.readLine();
        System.out.print("Enter player name> ");
        String name = in.readLine();
        if (path == null || name == null) {
            return;
        }
        try {
            play(new CastleGame(new File(path), name), in);
        } catch (InvalidCastleFileException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void play(CastleGame game, BufferedReader in) throws IOException {
        System.out.println("Castle loaded successfully.");
        while (!game.isWon() && !game.isLost()) {
            game.status();
            System.out.println("1 Move");
            System.out.println("2 Collect");
            System.out.println("3 Use item");
            System.out.println("4 Undo");
            System.out.println("5 View inventory");
            System.out.println("6 View missions");
            System.out.println("7 Quit");
            String choice = in.readLine();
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
            System.out.println("Score: " + game.getScore());
            LEADERBOARD.add(game.getPlayer(), game.getScore());
        } else {
            System.out.println("You ran out of moves. Game over.");
        }
    }

    private static void handle(CastleGame game, String choice, BufferedReader in)
            throws IOException, InvalidActionException {
        if ("1".equals(choice)) {
            System.out.print("Move to> ");
            game.move(in.readLine());
        } else if ("2".equals(choice)) {
            System.out.print("Item ID> ");
            game.collect(in.readLine());
        } else if ("3".equals(choice)) {
            System.out.print("Use item> ");
            String id = in.readLine();
            System.out.print("Door to> ");
            game.useItem(id, in.readLine());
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
