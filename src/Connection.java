public class Connection {
    public final Room a,b; public final String keyId; public boolean locked;
    public Connection(Room a, Room b, String keyId){this.a=a;this.b=b;this.keyId=keyId;this.locked=keyId!=null;}
    public Room other(Room r){return r==a?b:a;}
}
