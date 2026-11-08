import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataLoader {

    private Map<String, Instructor> instructors;
    private List<Course> courses;
    private List<Room> rooms;
    private List<SpecialRequest> requests;
    private List<String> warnings;

    public DataLoader() {
        this.instructors = new HashMap<>();
        this.courses = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.requests = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }

    public boolean load(String directory) {
        System.out.println(
                "Input file loading is not implemented yet."
        );
        return false;
    }

    public Map<String, Instructor> getInstructors() {
        return instructors;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<SpecialRequest> getRequests() {
        return requests;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}