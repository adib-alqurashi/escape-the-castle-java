/**
 * An item that can be collected by the player.
 */
public class Item {
    private final String id;
    private final String name;
    private String roomName;

    /**
     * @param id       the unique item identifier
     * @param name     the display name
     * @param roomName the room that initially holds the item
     */
    public Item(String id, String name, String roomName) {
        this.id = id;
        this.name = name;
        this.roomName = roomName;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** @return the room that currently holds the item, or null when it has been collected */
    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    @Override
    public String toString() {
        return id + " (" + name + ")";
    }
}
