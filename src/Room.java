/**
 * A room of the castle. The rooms and their doors form a graph stored as
 * adjacency lists: each room keeps the list of its own doors, ordered by the
 * order in which the neighbouring rooms are declared in the castle file.
 */
public class Room {
    private final String name;
    private final int index;
    private final SimpleList<Connection> doors = new SimpleList<Connection>();

    /**
     * @param name  the unique room name
     * @param index the position of the room in the castle file
     */
    public Room(String name, int index) {
        this.name = name;
        this.index = index;
    }

    public String getName() {
        return name;
    }

    /**
     * Adds a door that leads out of this room, keeping the doors ordered by the
     * declaration order of the room on the other side, in O(degree) time.
     *
     * @param door a door that leads out of this room
     */
    public void addDoor(Connection door) {
        int neighbour = door.other(this).index;
        SimpleList.Cursor<Connection> cursor = doors.cursor();
        int position = 0;
        while (cursor.hasNext() && cursor.next().other(this).index <= neighbour) {
            position++;
        }
        doors.add(position, door);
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
