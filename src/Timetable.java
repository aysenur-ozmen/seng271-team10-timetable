import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Timetable {

    private ConstraintChecker checker;
    private List<Session> scheduled;
    private Map<Session, String> unscheduled;
    private List<String> warnings;
    private List<String> inputWarnings;
    private List<String> lastViolations;

    public Timetable() {
        checker = new ConstraintChecker();
        scheduled = new ArrayList<>();
        unscheduled = new HashMap<>();
        warnings = new ArrayList<>();
        inputWarnings = new ArrayList<>();
        lastViolations = new ArrayList<>();
    }

    // Only call after the candidate passes hard checks.
    public void assign(Session session, TimeSlot slot, Room room) {
        session.setSlot(slot);
        session.setRoom(room);

        if (!scheduled.contains(session)) {
            scheduled.add(session);
        }

        unscheduled.remove(session);
    }

    public boolean move(Session session, TimeSlot slot, Room room) {
        lastViolations.clear();
        lastViolations.add(
                "Manual move validation is not implemented yet."
        );

        // Preserve the original assignment.
        return false;
    }

    public void remove(Session session) {
        if (!scheduled.remove(session)) {
            return;
        }

        session.setRoom(null);
        session.setSlot(null);
        unscheduled.put(session, "Assignment removed manually.");
        refreshWarnings();
    }

    public void refreshWarnings() {
        // Full soft constraint checking will be added later.
        System.out.println(
                "Warning recalculation is not implemented yet."
        );
    }

    public void setInputWarnings(List<String> inputWarnings) {
        this.inputWarnings = new ArrayList<>(inputWarnings);
    }

    public List<String> getLastViolations() {
        return new ArrayList<>(lastViolations);
    }

    public List<Session> getScheduled() {
        return new ArrayList<>(scheduled);
    }

    public Map<Session, String> getUnscheduled() {
        return new HashMap<>(unscheduled);
    }

    public List<String> getWarnings() {
        List<String> result = new ArrayList<>(inputWarnings);
        result.addAll(warnings);
        return result;
    }
    public void markUnscheduled(Session session, String reason) {
        scheduled.remove(session);
        session.setRoom(null);
        session.setSlot(null);
        unscheduled.put(session, reason);
    }
}