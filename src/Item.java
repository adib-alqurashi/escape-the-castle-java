public class Item {
    public final String id;
    public final String name;
    public String roomName;
    public boolean missionItem;
    public Item(String id, String name, String roomName, boolean missionItem) {
        this.id=id; this.name=name; this.roomName=roomName; this.missionItem=missionItem;
    }
    public String toString(){ return id+" ("+name+")"; }
}
