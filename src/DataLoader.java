import java.util.ArrayList;
import java.util.List;

public class DataLoader {
    private List<String> warnings;

    public DataLoader() {
        this.warnings = new ArrayList<>();
    }

    public List<Course> loadCourses(String filepath) {
        return new ArrayList<>();
    }

    public List<Room> loadRooms(String filepath) {
        return new ArrayList<>();
    }

    public List<String> getWarnings() {
        return warnings;
    }
}