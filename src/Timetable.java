import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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
        if (!scheduled.contains(session)) {
            lastViolations.add("Session is not assigned.");
            return false;
        }
        if (slot.getDay() < 0 || slot.getDay() > 4
                || slot.getStartHour() < 9 || slot.getStartHour() > 17) {
            lastViolations.add("HC-04: Invalid working hours");
            return false;
        }

        lastViolations.addAll(checker.hardViolations(session, slot, room, this, session));
        if (!lastViolations.isEmpty()) {
            return false;
        }

        assign(session, slot, room);
        refreshWarnings();
        return true;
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
        warnings.clear();
        for (Session session : scheduled) {
            for (String warning : checker.softWarnings(
                    session, session.getSlot(), session.getRoom(), this, session)) {
                warnings.add(session.getId() + ": " + warning);
            }
        }

        for (int year = 1; year <= 4; year++) {
            for (int day = 0; day < 5; day++) {
                int hours = gapHours(year, day, null);
                if (hours > 0) {
                    String dayName = DayOfWeek.of(day + 1).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                    warnings.add("SC-03: Year " + year + " has " + hours
                            + " hour(s) between classes on " + dayName);
                }
            }
        }
    }

    public int addedGapHours(int year, TimeSlot candidate) {
        int day = candidate.getDay();
        return gapHours(year, day, candidate) - gapHours(year, day, null);
    }

    // Hard checks ensure that classes for the same year group do not overlap.
    private int gapHours(int year, int day, TimeSlot candidate) {
        int firstStart = candidate == null ? 17 : candidate.getStartHour();
        int lastEnd = candidate == null ? 9 : candidate.endHour();
        int teachingHours = candidate == null ? 0 : candidate.getDuration();

        for (Session session : scheduled) {
            TimeSlot slot = session.getSlot();
            if (session.getCourse().getYear() != year || slot.getDay() != day) {
                continue;
            }
            firstStart = Math.min(firstStart, slot.getStartHour());
            lastEnd = Math.max(lastEnd, slot.endHour());
            teachingHours += slot.getDuration();
        }

        return teachingHours == 0 ? 0 : lastEnd - firstStart - teachingHours;
    }

    public void setRequests(List<SpecialRequest> requests) {
        checker.setRequests(requests);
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
