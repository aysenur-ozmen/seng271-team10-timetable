import java.util.*;
import java.util.stream.Collectors;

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
        java.nio.file.Path folder = java.nio.file.Path.of("output");
        java.nio.file.Path file = folder.resolve("timetable-results.txt");
        StringBuilder report = new StringBuilder();

        for (int year = 1; year <= 4; year++) {
            report.append("\n=== YEAR ").append(year).append(" TIMETABLE ===\n");

            for (Session session : timetable.getScheduled()) {
                if (session.getCourse().getYear() == year) {
                    TimeSlot slot = session.getSlot();
                    report.append(String.format(
                            "%s %02d:00-%02d:00 | %s | %s | Room: %s%n",
                            days[slot.getDay()],
                            slot.getStartHour(),
                            slot.endHour(),
                            session.getId(),
                            session.getCourse().getTitle(),
                            session.getRoom().getId()));
                }
            }
        }

        report.append("\n=== UNASSIGNED SESSIONS ===\n");
        if (timetable.getUnscheduled().isEmpty()) {
            report.append("None\n");
        }
        timetable.getUnscheduled().forEach((session, reason) ->
                report.append(session.getId()).append(": ").append(reason).append('\n'));

        report.append("\n=== WARNINGS ===\n");
        for (String warning : timetable.getWarnings()) {
            report.append(warning).append('\n');
        }

        try {
            java.nio.file.Files.createDirectories(folder);
            java.nio.file.Files.writeString(file, report.toString());
            System.out.println("Results exported to: " + file.toAbsolutePath());
        } catch (java.io.IOException e) {
            System.out.println("Could not export results: " + e.getMessage());
        }
    }

    public String createEmail(Session session) {
        return createEmail(session, List.of());
    }

    public String createEmail(Session session, List<SpecialRequest> requests) {
        Course course = session.getCourse();
        String requestedTimes = requests.stream()
                .filter(request -> "FIXED_TIME".equals(request.getType()) && request.appliesTo(session))
                .map(request -> {
                    String time = request.getValue().replaceFirst(
                            "^([A-Za-z]{3}):([0-9]{2})-([0-9]{2})$", "$1 $2:00-$3:00");
                    String priority = request.isMandatory() ? "mandatory" : "preferred";
                    return "Requested time: " + time + " (" + priority + ")\n";
                })
                .distinct()
                .collect(Collectors.joining());

        return "Subject: Classroom request for " + session.getId() + "\n\n"
                + "Dear Scheduling Office,\n\n"
                + "Could you provide a suitable room for this session?\n\n"
                + "Course: " + course.getTitle() + "\n"
                + "Session: " + session.getId() + "\n"
                + "Students: " + course.getStudents() + "\n"
                + "Required room type: " + session.getRequiredRoomType() + "\n"
                + requestedTimes
                + "Duration: " + session.getDuration() + " hour(s)\n\n"
                + "Best regards,\n"
                + "Department Scheduling Team\n";
    }

    public void saveEmail(Session session, String text) {
        java.nio.file.Path folder = java.nio.file.Path.of("output");
        String safeId = session.getId().replaceAll("[^a-zA-Z0-9_-]", "_");
        java.nio.file.Path file = folder.resolve("classroom-request-" + safeId + ".txt");

        try {
            java.nio.file.Files.createDirectories(folder);
            java.nio.file.Files.writeString(file, text);
            System.out.println("Email draft saved to: " + file.toAbsolutePath());
        } catch (java.io.IOException e) {
            System.out.println("Could not save the email draft: " + e.getMessage());
        }
    }
}
