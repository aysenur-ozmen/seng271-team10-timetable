import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Timetable {
    private List<Session> scheduled;
    private Map<Session, String> unscheduled;
    private List<String> warnings;
    private ConstraintChecker checker;

    public Timetable() {
        this.scheduled = new ArrayList<>();
        this.unscheduled = new HashMap<>();
        this.warnings = new ArrayList<>();
        this.checker = new ConstraintChecker();
    }

    public void assign(Session s, TimeSlot t, Room r) {
        scheduled.add(s);
    }

    public void remove(Session s) {
        scheduled.remove(s);
    }

    public boolean move(Session s, TimeSlot t, Room r) {
        return true;
    }

    public void refreshWarnings() {
        System.out.println("Refreshing warnings...");
    }

    public String getViolationDetails(Session s) {
        return unscheduled.get(s);
    }

    public List<Session> getScheduled() {
        return scheduled;
    }

    public Map<Session, String> getUnscheduled() {
        return unscheduled;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}