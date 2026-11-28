import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * The state and rules of one game of Escape the Castle. The castle is loaded
 * from a text file, and every player action is validated against the rules.
 */
public class CastleGame {
    private static final String COLLECT = "COLLECT";
    private static final String REACH = "REACH";

    private final SimpleList<Room> rooms = new SimpleList<Room>();
    private final SimpleList<Connection> connections = new SimpleList<Connection>();
    private final SimpleList<Item> items = new SimpleList<Item>();
    private final SimpleList<String> missions = new SimpleList<String>();
    private SimpleList<Item> inventory = new SimpleList<Item>();
    private final SimpleList<Action> history = new SimpleList<Action>();

    private Room current;
    private Room start;
    private Room exit;
    private final String player;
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

    private Room room(String name) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).name.equals(name)) {
                return rooms.get(i);
            }
        }
        return null;
    }

    private Item item(String id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id.equals(id)) {
                return items.get(i);
            }
        }
        return null;
    }

    private Connection connection(Room a, Room b) {
        for (int i = 0; i < connections.size(); i++) {
            Connection c = connections.get(i);
            if ((c.a == a && c.b == b) || (c.a == b && c.b == a)) {
                return c;
            }
        }
        return null;
    }

    private int indexMission(String id) {
        for (int i = 0; i < missions.size(); i++) {
            if (missions.get(i).equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private static void require(boolean condition, String message) throws InvalidCastleFileException {
        if (!condition) {
            throw new InvalidCastleFileException("Invalid castle file: " + message);
        }
    }

    private void parse(File file) throws InvalidCastleFileException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.length() == 0 || line.startsWith("#")) {
                    continue;
                }
                String[] p = line.split(",");
                for (int i = 0; i < p.length; i++) {
                    p[i] = p[i].trim();
                }
                parseRecord(p);
            }
        } catch (IOException e) {
            throw new InvalidCastleFileException("Cannot read the castle file: " + e.getMessage());
        }
        require(start != null, "missing START record");
        require(exit != null, "missing EXIT record");
        require(moves > 0, "missing or invalid MOVES record");
        require(missions.size() > 0, "no missions defined");
        validateMissions();
        current = start;
    }

    private void parseRecord(String[] p) throws InvalidCastleFileException {
        String type = p[0];
        if (type.equals("ROOM")) {
            require(p.length == 2, "bad ROOM record");
            require(room(p[1]) == null, "duplicate room " + p[1]);
            rooms.add(new Room(p[1]));
        } else if (type.equals("CONNECT")) {
            require(p.length == 3 || p.length == 4, "bad CONNECT record");
            Room a = room(p[1]);
            Room b = room(p[2]);
            require(a != null && b != null, "unknown room in CONNECT record");
            connections.add(new Connection(a, b, p.length == 4 ? p[3] : null));
        } else if (type.equals("ITEM")) {
            require(p.length == 4, "bad ITEM record");
            require(item(p[1]) == null, "duplicate item " + p[1]);
            require(room(p[3]) != null, "unknown room in ITEM record");
            items.add(new Item(p[1], p[2], p[3]));
        } else if (type.equals("MISSION")) {
            require(p.length == 3, "bad MISSION record");
            require(p[1].equals(COLLECT) || p[1].equals(REACH), "unknown mission type " + p[1]);
            missions.add(p[1] + ":" + p[2]);
        } else if (type.equals("START")) {
            require(p.length == 2 && room(p[1]) != null, "bad START record");
            start = room(p[1]);
        } else if (type.equals("EXIT")) {
            require(p.length == 2 && room(p[1]) != null, "bad EXIT record");
            exit = room(p[1]);
        } else if (type.equals("MOVES")) {
            require(p.length == 2, "bad MOVES record");
            try {
                moves = Integer.parseInt(p[1]);
            } catch (NumberFormatException e) {
                throw new InvalidCastleFileException("Invalid castle file: bad MOVES record");
            }
        } else {
            throw new InvalidCastleFileException("Invalid castle file: unknown record " + type);
        }
    }

    private void validateMissions() throws InvalidCastleFileException {
        for (int i = 0; i < missions.size(); i++) {
            String id = missionId(i);
            boolean last = i == missions.size() - 1;
            if (missions.get(i).startsWith(REACH)) {
                require(last, "the REACH mission must be the last mission");
                require(id.equals(exit.name), "the REACH mission must target the exit room");
            } else {
                require(!last, "the last mission must be a REACH mission");
                require(item(id) != null, "unknown item in MISSION record: " + id);
            }
        }
    }

    private String missionId(int index) {
        String mission = missions.get(index);
        return mission.substring(mission.indexOf(':') + 1);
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
        Room target = room(name);
        Connection door = target == null ? null : connection(current, target);
        if (door == null) {
            throw new InvalidActionException(name + " is not connected to " + current.name + ".");
        }
        if (door.locked) {
            throw new InvalidActionException("The door to " + name + " is locked.");
        }
        if (target == exit && activeMission < missions.size() - 1) {
            throw new InvalidActionException("You cannot enter the Exit before completing all earlier missions.");
        }
        Action action = new Action(Action.MOVE);
        action.from = current;
        action.to = target;
        history.addFirst(action);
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
        Item found = item(id);
        if (found == null || found.roomName == null || !found.roomName.equals(current.name)) {
            throw new InvalidActionException("Item " + id + " is not in this room.");
        }
        int index = indexMission(COLLECT + ":" + id);
        if (index >= 0 && index != activeMission) {
            throw new InvalidActionException(
                    "That mission item cannot be collected yet. Current mission: " + missionText());
        }
        Action action = new Action(Action.COLLECT);
        action.item = found;
        action.from = current;
        found.roomName = null;
        inventory.add(found);
        history.addFirst(action);
        if (index == activeMission) {
            activeMission++;
        }
        cost();
    }

    private String missionText() {
        if (activeMission >= missions.size()) {
            return "Reach " + exit.name;
        }
        String id = missionId(activeMission);
        if (activeMission == missions.size() - 1) {
            return "Reach " + id;
        }
        return "Collect " + item(id).name;
    }

    /**
     * Uses a key from the inventory to unlock a door of the current room.
     *
     * @param id       the item identifier of the key
     * @param roomName the room that the locked door leads to
     * @throws InvalidActionException if the key cannot be used
     */
    public void useItem(String id, String roomName) throws InvalidActionException {
        Item key = null;
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).id.equals(id)) {
                key = inventory.get(i);
            }
        }
        if (key == null) {
            throw new InvalidActionException("You do not have item " + id + ".");
        }
        Room target = room(roomName);
        Connection door = target == null ? null : connection(current, target);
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
        removeInventory(key);
        Action action = new Action(Action.UNLOCK);
        action.item = key;
        action.door = door;
        history.addFirst(action);
        cost();
    }

    private void removeInventory(Item x) {
        SimpleList<Item> remaining = new SimpleList<Item>();
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i) != x) {
                remaining.add(inventory.get(i));
            }
        }
        inventory = remaining;
    }

    /**
     * Reverts the most recent action. The undo itself costs one move.
     *
     * @throws InvalidActionException if there is nothing to undo
     */
    public void undo() throws InvalidActionException {
        if (history.size() == 0) {
            throw new InvalidActionException("Nothing to undo.");
        }
        Action action = history.removeFirst();
        if (action.type == Action.MOVE) {
            current = action.from;
        } else if (action.type == Action.COLLECT) {
            removeInventory(action.item);
            action.item.roomName = action.from.name;
            if (activeMission > 0 && missionId(activeMission - 1).equals(action.item.id)) {
                activeMission--;
            }
        } else {
            action.door.locked = true;
            inventory.add(action.item);
        }
        cost();
    }

    /** Prints the inventory. */
    public void showInventory() {
        System.out.println("Inventory: " + (inventory.size() == 0 ? "empty" : ""));
        for (int i = 0; i < inventory.size(); i++) {
            System.out.println("  " + inventory.get(i));
        }
    }

    /** Prints every mission with its state. */
    public void showMissions() {
        for (int i = 0; i < missions.size(); i++) {
            String state = i < activeMission ? "COMPLETED" : i == activeMission ? "ACTIVE" : "PENDING";
            System.out.println((i + 1) + ". " + state + " - " + missionId(i));
        }
    }

    /** Prints the location, moves, inventory, current mission, and connected rooms. */
    public void status() {
        System.out.println("Location: " + current.name);
        System.out.println("Moves remaining: " + moves);
        showInventory();
        System.out.println("Current mission: " + missionText());
        System.out.println("Connected rooms:");
        for (int i = 0; i < connections.size(); i++) {
            Connection c = connections.get(i);
            if (c.a == current || c.b == current) {
                System.out.println(" - " + c.other(current).name + (c.locked ? " [LOCKED]" : ""));
            }
        }
    }

    public boolean isWon() {
        return won;
    }

    public boolean isLost() {
        return lost;
    }

    /** @return the moves remaining after a win, or 0 otherwise */
    public int getScore() {
        return won ? moves : 0;
    }

    public String getPlayer() {
        return player;
    }
}
