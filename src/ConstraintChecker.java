import java.util.ArrayList;
import java.util.List;

public class ConstraintChecker {
    private List<SpecialRequest> requests;

    public ConstraintChecker() {
        this.requests = new ArrayList<>();
    }

    public List<String> hardViolations(Session s, TimeSlot t, Room r, TimeTable tt, Session ignored) {
        List<String> violations = new ArrayList<>();
        return violations;
    }

    public List<String> softWarnings(Session s, TimeSlot t, Room r, TimeTable tt, Session ignored) {
        List<String> warnings = new ArrayList<>();
        return warnings;
    }
}