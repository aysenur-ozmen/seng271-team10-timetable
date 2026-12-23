import java.util.*;

public class Scheduler {

    private ConstraintChecker checker = new ConstraintChecker();
    private List<SpecialRequest> requests = new ArrayList<>();

    public void setRequests(List<SpecialRequest> requests) {
        this.requests = new ArrayList<>(requests);
        checker.setRequests(requests);
    }

    public Timetable generate(List<Course> courses, List<Room> rooms) {

        Timetable timetable = new Timetable();
        timetable.setRequests(requests);
        List<Session> sessions = new ArrayList<>();

        for (Course course : courses) {
            sessions.addAll(course.createSessions());
        }

        for (Session session : sessions) {
            session.setRoom(null);
            session.setSlot(null);
        }

        sessions.sort(
                Comparator.comparingInt(
                                (Session s) -> hasFixedTime(s) ? 0 : 1)
                        .thenComparing(
                                Comparator.comparingInt(Session::getDuration)
                                        .reversed())
                        .thenComparing(
                                Comparator.comparingInt(
                                                (Session s) -> s.getCourse().getStudents())
                                        .reversed())
                        .thenComparing(s -> s.getCourse().getCode())
                        .thenComparingInt(s -> "Theory".equals(s.getType()) ? 0 : 1)
        );

        for (Session session : sessions) {

            TimeSlot bestSlot = null;
            Room bestRoom = null;
            int bestScore = Integer.MAX_VALUE;
            int bestGapChange = Integer.MAX_VALUE;
            Set<String> reasons = new LinkedHashSet<>();
            boolean suitableRoomExists = false;

            for (Room room : rooms) {

                if (!room.getType().equals(
                        session.getRequiredRoomType())
                        || room.getCapacity()
                        < session.getCourse().getStudents()) {
                    continue;
                }

                suitableRoomExists = true;

                for (int day = 0; day < 5; day++) {

                    for (int hour = 9;
                         hour + session.getDuration() <= 17;
                         hour++) {

                        TimeSlot slot = new TimeSlot(
                                day, hour, session.getDuration());

                        List<String> violations =
                                checker.hardViolations(
                                        session, slot, room,
                                        timetable, null);

                        if (!violations.isEmpty()) {
                            reasons.addAll(violations);
                            continue;
                        }

                        int score = checker.candidateWarningCount(session, slot, room, timetable);
                        int gapChange = timetable.addedGapHours(session.getCourse().getYear(), slot);

                        if (score < bestScore || (score == bestScore && gapChange < bestGapChange)) {
                            bestScore = score;
                            bestGapChange = gapChange;
                            bestSlot = slot;
                            bestRoom = room;
                        }
                    }
                }
            }

            if (bestSlot != null) {
                timetable.assign(session, bestSlot, bestRoom);
            } else if (!suitableRoomExists) {
                timetable.markUnscheduled(
                        session, "NO ROOM: No suitable room.");
            } else {
                timetable.markUnscheduled(
                        session, "CONSTRAINT: "
                                + String.join("; ", reasons));
            }
        }

        timetable.refreshWarnings();
        return timetable;
    }

    private boolean hasFixedTime(Session session) {

        for (SpecialRequest request : requests) {

            if (request.isMandatory()
                    && request.appliesTo(session)
                    && request.getType().equals("FIXED_TIME")) {
                return true;
            }
        }

        return false;
    }
}
