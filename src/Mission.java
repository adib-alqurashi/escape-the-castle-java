/**
 * One mission of the castle: either collect an item or reach the exit room.
 */
public class Mission {
    public final boolean reach;
    public final String target;

    /**
     * @param reach  true for a mission that is completed by entering a room
     * @param target the item identifier to collect, or the room name to reach
     */
    public Mission(boolean reach, String target) {
        this.reach = reach;
        this.target = target;
    }
}
