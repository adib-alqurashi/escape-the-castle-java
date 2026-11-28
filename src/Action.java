/**
 * A successful player action, recorded so that it can be undone.
 */
public class Action {
    public static final int MOVE = 1;
    public static final int COLLECT = 2;
    public static final int UNLOCK = 3;

    public final int type;
    public Room from;
    public Room to;
    public Item item;
    public Connection door;

    /**
     * @param type one of MOVE, COLLECT, or UNLOCK
     */
    public Action(int type) {
        this.type = type;
    }
}
