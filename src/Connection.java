/**
 * An undirected door between two rooms. A door is locked when a key
 * identifier is assigned to it, and it stays locked until that key is used.
 */
public class Connection {
    private final Room a;
    private final Room b;
    private final String keyId;
    private boolean locked;

    /**
     * @param a     the first room
     * @param b     the second room
     * @param keyId the identifier of the key that opens the door, or null for an open door
     */
    public Connection(Room a, Room b, String keyId) {
        this.a = a;
        this.b = b;
        this.keyId = keyId;
        this.locked = keyId != null;
    }

    /**
     * @param r one of the two connected rooms
     * @return the room on the other side of the door
     */
    public Room other(Room r) {
        return r == a ? b : a;
    }

    /** @return the identifier of the key that opens the door, or null for an open door */
    public String getKeyId() {
        return keyId;
    }

    public boolean isLocked() {
        return locked;
    }

    public void lock() {
        locked = true;
    }

    public void unlock() {
        locked = false;
    }
}
