import java.util.ArrayList;
import java.util.List;

public class ConstraintChecker {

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

            if ("FIXED_TIME".equals(request.getType())) {

                String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri"};

                String actual = String.format(
                        "%s:%02d-%02d",
                        days[t.getDay()],
                        t.getStartHour(),
                        t.endHour()
                );

                if (!actual.equals(request.getValue())) {
                    violations.add("HC-08: Fixed time required");
                }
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
}