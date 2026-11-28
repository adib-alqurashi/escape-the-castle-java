import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * The state and rules of one game of Escape the Castle. The castle is loaded
 * from a text file, and every player action is validated against the rules.
 *
 * <p>Data structures: a hash table for rooms and items, adjacency lists for the
 * doors of each room, a linked list for the inventory and the missions, and a
 * stack for the action history.
 */
public class CastleGame {
    private static final String COLLECT = "COLLECT";
    private static final String REACH = "REACH";
    private static final int COIN_BONUS = 10;
    private static final LeaderBoard LEADERBOARD = new LeaderBoard();

    private final SimpleHashMap<Room> rooms = new SimpleHashMap<Room>();
    private final SimpleHashMap<Item> items = new SimpleHashMap<Item>();
    private final SimpleList<Mission> missions = new SimpleList<Mission>();
    private final SimpleHashMap<Integer> missionOfItem = new SimpleHashMap<Integer>();
    private final SimpleList<Item> inventory = new SimpleList<Item>();
    private final SimpleStack<Action> history = new SimpleStack<Action>();

    private String startName;
    private String exitName;
    private Room current;
    private Room exit;
    private String player;
    private int initialMoves;
    private int moves;
    private int activeMission;
    private boolean won;
    private boolean lost;

    /**
     * Loads a castle and starts a game.
     *
     * @param file       the castle configuration file
     * @param playerName the name of the player
     * @throws InvalidCastleFileException if the file cannot be read or is malformed
     */
    public CastleGame(File file, String playerName) throws InvalidCastleFileException {
        player = playerName;
        parse(file);
    }

    private static void require(boolean condition, String message) throws InvalidCastleFileException {
        if (!condition) {
            throw new InvalidCastleFileException("Invalid castle file: " + message);
        }
    }

    private static SimpleList<String[]> readRecords(File file) throws InvalidCastleFileException {
        SimpleList<String[]> records = new SimpleList<String[]>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.length() == 0 || line.startsWith("#")) {
                    continue;
                }
                String[] fields = line.split(",");
                require(fields.length > 0, "empty record");
                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].trim();
                }
                records.add(fields);
            }
        } catch (IOException e) {
            throw new InvalidCastleFileException("Cannot read the castle file: " + e.getMessage());
        }
        return records;
    }

    /**
     * Rooms are created first, so the other records may appear in any order.
     */
    private void parse(File file) throws InvalidCastleFileException {
        SimpleList<String[]> records = readRecords(file);
        SimpleList<String> lockKeys = new SimpleList<String>();
        SimpleList.Cursor<String[]> cursor = records.cursor();
        while (cursor.hasNext()) {
            String[] fields = cursor.next();
            if (fields[0].equals("ROOM")) {
                parseRoom(fields);
            }
        }
        cursor = records.cursor();
        while (cursor.hasNext()) {
            String[] fields = cursor.next();
            if (!fields[0].equals("ROOM")) {
                parseRecord(fields, lockKeys);
            }
        }
        require(startName != null, "missing START record");
        require(exitName != null, "missing EXIT record");
        require(initialMoves > 0, "missing or invalid MOVES record");
        require(missions.size() > 0, "no missions defined");
        current = rooms.get(startName);
        exit = rooms.get(exitName);
        require(current != null, "unknown START room " + startName);
        require(exit != null, "unknown EXIT room " + exitName);
        moves = initialMoves;
        validateMissions();
        SimpleList.Cursor<String> keys = lockKeys.cursor();
        while (keys.hasNext()) {
            String key = keys.next();
            require(items.containsKey(key), "door key " + key + " is not a defined item");
        }
    }

    private void parseRoom(String[] p) throws InvalidCastleFileException {
        require(p.length == 2 && p[1].length() > 0, "bad ROOM record");
        require(!rooms.containsKey(p[1]), "duplicate room " + p[1]);
        rooms.put(p[1], new Room(p[1]));
    }

    private void parseRecord(String[] p, SimpleList<String> lockKeys) throws InvalidCastleFileException {
        String type = p[0];
        if (type.equals("CONNECT")) {
            require(p.length == 3 || p.length == 4, "bad CONNECT record");
            Room a = rooms.get(p[1]);
            Room b = rooms.get(p[2]);
            require(a != null && b != null, "unknown room in CONNECT record");
            require(a != b, "a room cannot connect to itself: " + p[1]);
            require(a.doorTo(b) == null, "duplicate connection between " + p[1] + " and " + p[2]);
            String key = p.length == 4 ? p[3] : null;
            require(key == null || key.length() > 0, "empty key in CONNECT record");
            Connection door = new Connection(a, b, key);
            a.addDoor(door);
            b.addDoor(door);
            if (key != null) {
                lockKeys.add(key);
            }
        } else if (type.equals("ITEM")) {
            require(p.length == 4 && p[1].length() > 0, "bad ITEM record");
            require(!items.containsKey(p[1]), "duplicate item " + p[1]);
            require(rooms.containsKey(p[3]), "unknown room in ITEM record");
            items.put(p[1], new Item(p[1], p[2], p[3]));
        } else if (type.equals("MISSION")) {
            require(p.length == 3 && p[2].length() > 0, "bad MISSION record");
            require(p[1].equals(COLLECT) || p[1].equals(REACH), "unknown mission type " + p[1]);
            missions.add(new Mission(p[1].equals(REACH), p[2]));
        } else if (type.equals("START")) {
            require(p.length == 2 && startName == null, "bad or duplicate START record");
            startName = p[1];
        } else if (type.equals("EXIT")) {
            require(p.length == 2 && exitName == null, "bad or duplicate EXIT record");
            exitName = p[1];
        } else if (type.equals("MOVES")) {
            require(p.length == 2 && initialMoves == 0, "bad or duplicate MOVES record");
            try {
                initialMoves = Integer.parseInt(p[1]);
            } catch (NumberFormatException e) {
                throw new InvalidCastleFileException("Invalid castle file: bad MOVES record");
            }
        } else {
            throw new InvalidCastleFileException("Invalid castle file: unknown record " + type);
        }
    }

    private void validateMissions() throws InvalidCastleFileException {
        SimpleList.Cursor<Mission> cursor = missions.cursor();
        int index = 0;
        while (cursor.hasNext()) {
            Mission mission = cursor.next();
            boolean last = index == missions.size() - 1;
            if (mission.reach) {
                require(last, "the REACH mission must be the last mission");
                require(mission.target.equals(exit.name), "the REACH mission must target the exit room");
            } else {
                require(!last, "the last mission must be a REACH mission");
                require(items.containsKey(mission.target), "unknown item in MISSION record: " + mission.target);
                require(!missionOfItem.containsKey(mission.target), "item " + mission.target + " is in two missions");
                missionOfItem.put(mission.target, Integer.valueOf(index));
            }
            index++;
        }
    }

    private void cost() {
        if (moves > 0) {
            moves--;
        }
        if (moves == 0 && !won) {
            lost = true;
        }
    }

    private void check() {
        if (activeMission == missions.size() - 1 && current == exit) {
            won = true;
            lost = false;
        }
    }

    /**
     * Moves the player to a connected room.
     *
     * @param name the destination room name
     * @throws InvalidActionException if the move breaks a rule
     */
    public void move(String name) throws InvalidActionException {
        if (won || lost) {
            throw new InvalidActionException("The game has ended.");
        }
        Room target = rooms.get(name);
        Connection door = target == null ? null : current.doorTo(target);
        if (door == null) {
            throw new InvalidActionException(name + " is not connected to " + current.name + ".");
        }
        if (door.locked) {
            throw new InvalidActionException("The door to " + name + " is locked.");
        }
        if (target == exit && activeMission < missions.size() - 1) {
            throw new InvalidActionException(
                    "You cannot enter " + exit.name + " before completing all earlier missions.");
        }
        Action action = new Action(Action.MOVE);
        action.from = current;
        action.to = target;
        history.push(action);
        current = target;
        cost();
        check();
    }

    /**
     * Collects an item from the current room.
     *
     * @param id the item identifier
     * @throws InvalidActionException if the collection breaks a rule
     */
    public void collect(String id) throws InvalidActionException {
        if (won || lost) {
            throw new InvalidActionException("The game has ended.");
        }
        Item found = items.get(id);
        if (found == null || found.roomName == null || !found.roomName.equals(current.name)) {
            throw new InvalidActionException("Item " + id + " is not in this room.");
        }
        Integer index = missionOfItem.get(id);
        if (index != null && index.intValue() != activeMission) {
            throw new InvalidActionException(
                    "That mission item cannot be collected yet. Current mission: " + missionText());
        }
        Action action = new Action(Action.COLLECT);
        action.item = found;
        action.from = current;
        found.roomName = null;
        inventory.add(found);
        history.push(action);
        if (index != null) {
            activeMission++;
        }
        cost();
    }

    private String missionText() {
        Mission mission = missions.get(Math.min(activeMission, missions.size() - 1));
        return describe(mission);
    }

    private String describe(Mission mission) {
        if (mission.reach) {
            return "Reach the " + mission.target;
        }
        return "Collect the " + items.get(mission.target).name;
    }

    /**
     * Uses a key from the inventory to unlock a door of the current room.
     *
     * @param id       the item identifier of the key
     * @param roomName the room that the locked door leads to
     * @throws InvalidActionException if the key cannot be used
     */
    public void useItem(String id, String roomName) throws InvalidActionException {
        if (won || lost) {
            throw new InvalidActionException("The game has ended.");
        }
        Item key = null;
        SimpleList.Cursor<Item> cursor = inventory.cursor();
        while (cursor.hasNext()) {
            Item candidate = cursor.next();
            if (candidate.id.equals(id)) {
                key = candidate;
            }
        }
        if (key == null) {
            throw new InvalidActionException("You do not have item " + id + ".");
        }
        Room target = rooms.get(roomName);
        Connection door = target == null ? null : current.doorTo(target);
        if (door == null) {
            throw new InvalidActionException(roomName + " is not connected to " + current.name + ".");
        }
        if (!door.locked) {
            throw new InvalidActionException("That door is already unlocked.");
        }
        if (!id.equals(door.keyId)) {
            throw new InvalidActionException("Item " + id + " cannot unlock that door.");
        }
        door.locked = false;
        inventory.remove(key);
        Action action = new Action(Action.UNLOCK);
        action.item = key;
        action.door = door;
        history.push(action);
        cost();
    }

    /**
     * Reverts the most recent successful action. The undo itself costs one
     * move and is not recorded, so it cannot be undone.
     *
     * @throws InvalidActionException if there is nothing to undo
     */
    public void undo() throws InvalidActionException {
        if (won || lost) {
            throw new InvalidActionException("The game has ended.");
        }
        Action action = history.pop();
        if (action == null) {
            throw new InvalidActionException("Nothing to undo.");
        }
        if (action.type == Action.MOVE) {
            current = action.from;
        } else if (action.type == Action.COLLECT) {
            inventory.remove(action.item);
            action.item.roomName = action.from.name;
            Integer index = missionOfItem.get(action.item.id);
            if (index != null) {
                activeMission = index.intValue();
            }
        } else {
            action.door.locked = true;
            inventory.add(action.item);
        }
        cost();
    }

    /** Prints the items carried, with identifier and name. */
    public void showInventory() {
        if (inventory.size() == 0) {
            System.out.println("Inventory: empty");
            return;
        }
        System.out.println("Inventory:");
        SimpleList.Cursor<Item> cursor = inventory.cursor();
        while (cursor.hasNext()) {
            System.out.println("  " + cursor.next());
        }
    }

    /** Prints every mission with its state. */
    public void showMissions() {
        SimpleList.Cursor<Mission> cursor = missions.cursor();
        int index = 0;
        while (cursor.hasNext()) {
            String state = index < activeMission ? "completed" : index == activeMission ? "active" : "pending";
            System.out.println((index + 1) + ". " + describe(cursor.next()) + " - " + state);
            index++;
        }
    }

    /** Prints the location, moves, inventory, current mission, and connected rooms. */
    public void status() {
        System.out.println("Location: " + current.name);
        System.out.println("Moves remaining: " + moves);
        showInventory();
        System.out.println("Current mission: " + missionText());
        System.out.println("Connected rooms:");
        SimpleList.Cursor<Connection> cursor = current.doors();
        while (cursor.hasNext()) {
            Connection door = cursor.next();
            System.out.println("  - " + door.other(current).name + (door.locked ? " [LOCKED]" : ""));
        }
    }

    private int coinBonus() {
        int coins = 0;
        SimpleList.Cursor<Item> cursor = inventory.cursor();
        while (cursor.hasNext()) {
            if (cursor.next().name.toLowerCase().contains("coin")) {
                coins++;
            }
        }
        return coins * COIN_BONUS;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isLost() {
        return lost;
    }

    /** @return the moves remaining plus 10 points per collected coin after a win, or 0 otherwise */
    public int getScore() {
        return won ? moves + coinBonus() : 0;
    }

    public int getMoves() {
        return moves;
    }

    /** @return the number of successful actions, including undo, that have been paid for */
    public int getActionsUsed() {
        return initialMoves - moves;
    }

    public int getMissionsCompleted() {
        return won ? missions.size() : activeMission;
    }

    public int getMissionCount() {
        return missions.size();
    }

    public int getRoomCount() {
        return rooms.size();
    }

    public int getItemCount() {
        return items.size();
    }

    public int getInventorySize() {
        return inventory.size();
    }

    public String getLocation() {
        return current.name;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String playerName) {
        player = playerName;
    }

    /**
     * Records the score of a player who escaped, in the leaderboard shared by all games.
     *
     * @param playerName the player name
     * @param score      the score
     */
    public static void addScore(String playerName, int score) {
        LEADERBOARD.add(playerName, score);
    }

    /** Prints the shared leaderboard from the highest score to the lowest. */
    public static void displayLeaderboard() {
        LEADERBOARD.display();
    }
}
