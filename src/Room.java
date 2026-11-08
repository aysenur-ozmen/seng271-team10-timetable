import java.util.ArrayList;
import java.util.List;

public class Room {
    private String id;
    private int capacity;
    private List<TimeSlot> availability;

    public Room(String id, int capacity) {
        this.id = id;
        this.capacity = capacity;
        this.availability = new ArrayList<>();
    }

    public boolean isAvailable(TimeSlot t) {
        return true;
    }

    public String getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<TimeSlot> getAvailability() {
        return availability;
    }
}