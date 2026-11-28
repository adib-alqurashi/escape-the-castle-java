/**
 * A room of the castle. The rooms and their doors form a graph stored as
 * adjacency lists: each room keeps the list of its own doors.
 */
public class Room {
    public final String name;
    private final SimpleList<Connection> doors = new SimpleList<Connection>();

    /**
     * @param name the unique room name
     */
    public Room(String name) {
        this.name = name;
    }

    /**
     * @param door a door that leads out of this room
     */
    public void addDoor(Connection door) {
        doors.add(door);
    }

    /**
     * @return a cursor over the doors of this room
     */
    public SimpleList.Cursor<Connection> doors() {
        return doors.cursor();
    }

    /**
     * Finds the door between this room and another room, in O(degree) time.
     *
     * @param other the room on the other side
     * @return the door, or null when the rooms are not connected
     */
    public Connection doorTo(Room other) {
        SimpleList.Cursor<Connection> cursor = doors.cursor();
        while (cursor.hasNext()) {
            Connection door = cursor.next();
            if (door.other(this) == other) {
                return door;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return name;
    }
}
