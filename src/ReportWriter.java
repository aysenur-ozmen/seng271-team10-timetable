import java.util.*;

public class ReportWriter {

    private final String[] days = {
            "Monday", "Tuesday", "Wednesday",
            "Thursday", "Friday"
    };

    public void showYear(Timetable timetable, int year) {

        System.out.println("\n=== YEAR " + year + " TIMETABLE ===");

        List<Session> sessions = timetable.getScheduled();

        sessions.sort(
                Comparator.comparingInt(
                                (Session s) -> s.getSlot().getDay())
                        .thenComparingInt(
                                s -> s.getSlot().getStartHour())
        );

        boolean found = false;

        for (Session s : sessions) {

            if (s.getCourse().getYear() == year) {
                printSession(s);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No assigned sessions.");
        }
    }

    private void printSession(Session s) {

        TimeSlot t = s.getSlot();

        System.out.printf(
                "%s %02d:00-%02d:00 | %s | %s | %s | Room: %s%n",
                days[t.getDay()],
                t.getStartHour(),
                t.endHour(),
                s.getId(),
                s.getCourse().getTitle(),
                s.getCourse().getInstructor().getName(),
                s.getRoom().getId()
        );
    }

    public void showProblems(Timetable timetable) {

        System.out.println("\n=== SCHEDULING PROBLEMS ===");

        if (timetable.getUnscheduled().isEmpty()) {
            System.out.println("No unassigned sessions.");
        } else {
            for (Map.Entry<Session, String> entry
                    : timetable.getUnscheduled().entrySet()) {

                System.out.println(
                        entry.getKey().getId()
                                + ": " + entry.getValue()
                );
            }
        }

        for (String warning : timetable.getWarnings()) {
            System.out.println(warning);
        }
    }

    public void showAll(Timetable timetable) {
        for (int year = 1; year <= 4; year++) {
            showYear(timetable, year);
        }
    }

    public void exportResults(Timetable timetable) {
        System.out.println("Export is not implemented yet.");
    }

    public String createEmail(Session session) {
        return "Email draft is not implemented yet.";
    }

    public void saveEmail(Session session, String text) {
        System.out.println("Email saving is not implemented yet.");
    }
}