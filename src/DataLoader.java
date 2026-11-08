import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataLoader {
    private Map<String, Instructor> instructors;
    private List<Course> courses;
    private List<Room> rooms;
    private List<SpecialRequest> requests;

    public DataLoader() {
        this.instructors = new HashMap<>();
        this.courses = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.requests = new ArrayList<>();
    }

    public boolean load(String directory) {
        // Data loading logic from CSV/TXT files will be implemented here
        System.out.println("Loading files from directory: " + directory);
        return true;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public Map<String, Instructor> getInstructors() {
        return instructors;
    }

    public List<SpecialRequest> getRequests() {
        return requests;
    }
}