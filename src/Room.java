import java.util.ArrayList;
import java.util.List;

public class Room {

    private String id;
    private String type;
    private int capacity;
    private List<TimeSlot> unavailable;

    public Room(String id, String type, int capacity) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailable = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<TimeSlot> getUnavailable() {
        return unavailable;
    }

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot blocked : unavailable) {
            if (blocked.overlaps(slot)) {
                return false;
            }
        }
        return true;
    }
}