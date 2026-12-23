import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ConstraintChecker {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};
    private List<SpecialRequest> requests = new ArrayList<>();

    public void setRequests(List<SpecialRequest> requests) {
        this.requests = new ArrayList<>(requests);
    }

    public List<String> hardViolations(
            Session s, TimeSlot t, Room r,
            Timetable tt, Session ignored) {

        List<String> violations = new ArrayList<>();

        if (t.getDay() < 0 || t.getDay() > 4
                || t.getStartHour() < 9
                || t.endHour() > 17
                || t.getDuration() != s.getDuration()) {
            violations.add("HC-04: Invalid working hours");
        }

        if (r.getCapacity() < s.getCourse().getStudents()) {
            violations.add("HC-05: Insufficient room capacity");
        }

        if (!r.getType().equals(s.getRequiredRoomType())) {
            violations.add("HC-06: Incorrect room type");
        }

        if (!s.getCourse().getInstructor().isAvailable(t)) {
            violations.add("HC-07: Instructor unavailable");
        }

        if (!r.isAvailable(t)) {
            violations.add("HC-09: Room unavailable");
        }

        for (Session other : tt.getScheduled()) {

            if (other == ignored || other == s) {
                continue;
            }

            if (other.getSlot() != null
                    && other.getSlot().overlaps(t)) {

                if (other.getCourse().getInstructor().getId()
                        .equals(s.getCourse().getInstructor().getId())) {
                    violations.add("HC-01: Instructor conflict");
                }

                if (other.getRoom().getId().equals(r.getId())) {
                    violations.add("HC-02: Room conflict");
                }

                if (other.getCourse().getYear()
                        == s.getCourse().getYear()) {
                    violations.add("HC-03: Year-group conflict");
                }
            }
        }

        for (SpecialRequest request : requests) {

            if (!request.isMandatory() || !request.appliesTo(s)) {
                continue;
            }

            if ("FIXED_TIME".equals(request.getType())
                    && !matchesFixedTime(t, request)) {
                violations.add("HC-08: Fixed time required");
            }

            if ("SPECIFIC_ROOM".equals(request.getType())
                    && !r.getId().equals(request.getValue())) {
                violations.add("Required room: "
                        + request.getValue());
            }
        }

        return violations;
    }

    public List<String> softWarnings(
            Session s, TimeSlot t, Room r,
            Timetable tt, Session ignored) {

        List<String> warnings = new ArrayList<>();

        if ("Laboratory".equals(s.getType()) && labPrecedesTheory(s, t, tt, ignored)) {
            warnings.add("SC-01: Laboratory scheduled before theory");
        }

        for (SpecialRequest request : requests) {
            if (!"PREFERRED".equalsIgnoreCase(request.getClassification())
                    || !request.appliesTo(s)) {
                continue;
            }

            if ("FIXED_TIME".equals(request.getType()) && !matchesFixedTime(t, request)) {
                warnings.add("Preferred time not met: " + request.getValue());
            }
            if ("SPECIFIC_ROOM".equals(request.getType()) && !r.getId().equals(request.getValue())) {
                warnings.add("Preferred room not met: " + request.getValue());
            }
        }

        List<TimeSlot> preferred =
                s.getCourse().getInstructor().getPreferred();

        if (!preferred.isEmpty()) {

            boolean suitable = false;

            for (TimeSlot p : preferred) {
                if (p.getDay() == t.getDay()
                        && p.getStartHour() <= t.getStartHour()
                        && p.endHour() >= t.endHour()) {
                    suitable = true;
                    break;
                }
            }

            if (!suitable) {
                warnings.add("SC-02: Outside preferred hours");
            }
        }

        return warnings;
    }

    public int candidateWarningCount(Session session, TimeSlot slot, Room room, Timetable timetable) {
        int count = softWarnings(session, slot, room, timetable, null).size();
        // When the lab is already assigned, consider its warning while choosing the theory slot.
        if ("Theory".equals(session.getType()) && labPrecedesTheory(session, slot, timetable, null)) {
            count++;
        }
        return count;
    }

    private boolean matchesFixedTime(TimeSlot slot, SpecialRequest request) {
        int day = slot.getDay();
        return day >= 0 && day < DAYS.length
                && request.getValue().equals(String.format(Locale.ROOT, "%s:%02d-%02d",
                DAYS[day], slot.getStartHour(), slot.endHour()));
    }

    private boolean labPrecedesTheory(Session session, TimeSlot slot, Timetable timetable, Session ignored) {
        boolean exceptionAllowed = requests.stream().anyMatch(request ->
                "LAB_BEFORE_THEORY".equals(request.getType())
                        && "ALLOW".equals(request.getValue())
                        && "EXCEPTION".equals(request.getClassification())
                        && request.appliesTo(session));
        if (exceptionAllowed) {
            return false;
        }

        boolean placingLab = "Laboratory".equals(session.getType());
        String partnerType = placingLab ? "Theory" : "Laboratory";
        for (Session other : timetable.getScheduled()) {
            if (other == ignored || other.getCourse() != session.getCourse()
                    || !partnerType.equals(other.getType()) || other.getSlot() == null) {
                continue;
            }

            TimeSlot lab = placingLab ? slot : other.getSlot();
            TimeSlot theory = placingLab ? other.getSlot() : slot;
            return lab.getDay() < theory.getDay()
                    || (lab.getDay() == theory.getDay() && lab.getStartHour() < theory.endHour());
        }
        return false;
    }
}
