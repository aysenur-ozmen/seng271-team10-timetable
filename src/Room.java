public class Room {
    private String id;
    private String type; // "Classroom" or "Laboratory"
    private int capacity;

    public Room(String id, String type, int capacity) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public int getCapacity() { return capacity; }
}