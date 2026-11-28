/**
 * A room of the castle, identified by its unique name.
 */
public class Room {
    public final String name;

    /**
     * @param name the unique room name
     */
    public Room(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
