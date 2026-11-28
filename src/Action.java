/**
 * A successful player action, recorded so that it can be undone. Instances are
 * immutable and are created with the factory methods.
 */
public class Action {
    public static final int MOVE = 1;
    public static final int COLLECT = 2;
    public static final int UNLOCK = 3;

    private final int type;
    private final Room from;
    private final Item item;
    private final Connection door;

    private Action(int type, Room from, Item item, Connection door) {
        this.type = type;
        this.from = from;
        this.item = item;
        this.door = door;
    }

    /**
     * @param from the room that the player left
     * @return the record of a move
     */
    public static Action move(Room from) {
        return new Action(MOVE, from, null, null);
    }

    /**
     * @param item the item that was collected
     * @param room the room that held the item
     * @return the record of a collection
     */
    public static Action collect(Item item, Room room) {
        return new Action(COLLECT, room, item, null);
    }

    /**
     * @param key  the consumed key
     * @param door the door that was unlocked
     * @return the record of an unlock
     */
    public static Action unlock(Item key, Connection door) {
        return new Action(UNLOCK, null, key, door);
    }

    public int getType() {
        return type;
    }

    /** @return the room that the player left, or the room that held a collected item */
    public Room getFrom() {
        return from;
    }

    public Item getItem() {
        return item;
    }

    public Connection getDoor() {
        return door;
    }
}
