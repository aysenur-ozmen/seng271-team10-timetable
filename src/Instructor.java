import java.util.ArrayList;
import java.util.List;

public class Instructor {

    private String id;
    private String name;
    private List<TimeSlot> unavailable;
    private List<TimeSlot> preferred;

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.unavailable = new ArrayList<>();
        this.preferred = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<TimeSlot> getUnavailable() {
        return unavailable;
    }

    public List<TimeSlot> getPreferred() {
        return preferred;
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