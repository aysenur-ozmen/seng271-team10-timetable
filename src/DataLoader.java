import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public class DataLoader {

    private Map<String, Instructor> instructors = new LinkedHashMap<>();
    private List<Course> courses = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();
    private List<SpecialRequest> requests = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();

    public boolean load(String directory) {

        warnings.clear();

        Map<String, Instructor> newInstructors = new LinkedHashMap<>();
        List<Course> newCourses = new ArrayList<>();
        List<Room> newRooms = new ArrayList<>();
        List<SpecialRequest> newRequests = new ArrayList<>();

        try {
            List<String> instructorLines = Files.readAllLines(
                    Path.of(directory, "instructors.txt"));

            List<String> courseLines = Files.readAllLines(
                    Path.of(directory, "courses.csv"));

            List<String> roomLines = Files.readAllLines(
                    Path.of(directory, "rooms.csv"));

            List<String> requestLines = Files.readAllLines(
                    Path.of(directory, "constraints.txt"));

            readRows(instructorLines, "instructors.txt", 0, "\\|", 4, p -> {
                require(!newInstructors.containsKey(p[0]), "Duplicate ID");

                Instructor instructor = new Instructor(p[0], p[1]);
                instructor.getUnavailable().addAll(parsePeriods(p[2]));
                instructor.getPreferred().addAll(parsePeriods(p[3]));

                newInstructors.put(p[0], instructor);
            });

            readRows(courseLines, "courses.csv", 1, ",", 7, p -> {
                int year = Integer.parseInt(p[2]);
                int theory = Integer.parseInt(p[4]);
                int lab = Integer.parseInt(p[5]);
                int students = Integer.parseInt(p[6]);

                require(year >= 1 && year <= 4, "Invalid year");
                require(theory >= 0 && theory <= 8
                        && lab >= 0 && lab <= 8
                        && theory + lab > 0, "Invalid hours");
                require(students > 0, "Invalid student count");
                require(newInstructors.containsKey(p[3]), "Unknown instructor");
                require(newCourses.stream().noneMatch(
                        c -> c.getCode().equals(p[0])), "Duplicate course");

                Course course = new Course(
                        p[0], p[1], year, newInstructors.get(p[3]),
                        theory, lab, students);

                course.createSessions();
                newCourses.add(course);
            });

            readRows(roomLines, "rooms.csv", 1, ",", 4, p -> {
                int capacity = Integer.parseInt(p[2]);

                require(capacity > 0, "Invalid capacity");
                require(p[1].equals("Classroom")
                        || p[1].equals("Laboratory"), "Invalid room type");
                require(newRooms.stream().noneMatch(
                        r -> r.getId().equals(p[0])), "Duplicate room");

                Room room = new Room(p[0], p[1], capacity);
                room.getUnavailable().addAll(parsePeriods(p[3]));

                newRooms.add(room);
            });

            readRows(requestLines, "constraints.txt", 0, "\\|", 5, p -> {
                require(newRequests.stream().noneMatch(
                        r -> r.getId().equals(p[0])), "Duplicate request");

                Session target = newCourses.stream()
                        .flatMap(c -> c.getSessions().stream())
                        .filter(s -> s.getId().equals(p[1]))
                        .findFirst().orElse(null);

                boolean normalClass = p[4].equals("MANDATORY")
                        || p[4].equals("PREFERRED");

                switch (p[2]) {
                    case "FIXED_TIME":
                        require(target != null && normalClass,
                                "Invalid fixed-time request");
                        List<TimeSlot> periods = parsePeriods(p[3]);
                        require(periods.size() == 1
                                && periods.get(0).getDuration()
                                == target.getDuration(), "Invalid duration");
                        break;

                    case "SPECIFIC_ROOM":
                        require(target != null && normalClass,
                                "Invalid room request");
                        require(newRooms.stream().anyMatch(
                                r -> r.getId().equals(p[3])), "Unknown room");
                        break;

                    case "UNAVAILABLE":
                        require(newInstructors.containsKey(p[1])
                                        && p[4].equals("MANDATORY"),
                                "Invalid availability request");
                        List<TimeSlot> blocked = parsePeriods(p[3]);
                        require(!blocked.isEmpty(), "Missing periods");
                        newInstructors.get(p[1])
                                .getUnavailable().addAll(blocked);
                        break;

                    case "LAB_BEFORE_THEORY":
                        require(p[3].equals("ALLOW")
                                        && p[4].equals("EXCEPTION")
                                        && newCourses.stream().anyMatch(c ->
                                        c.getCode().equals(p[1])
                                                && c.getTheoryHours() > 0
                                                && c.getLabHours() > 0),
                                "Invalid exception");
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Unknown request type");
                }

                newRequests.add(new SpecialRequest(
                        p[0], p[1], p[2], p[3], p[4]));
            });

        } catch (IOException e) {
            warnings.add("File error: " + e.getMessage());
            return false;
        }

        instructors = newInstructors;
        courses = newCourses;
        rooms = newRooms;
        requests = newRequests;

        return true;
    }

    private void readRows(List<String> lines, String file,
                          int start, String separator, int count,
                          java.util.function.Consumer<String[]> action) {
        for (int i = start; i < lines.size(); i++) {
            String line = lines.get(i).trim();

            if (line.isEmpty()) {
                continue;
            }

            try {
                String[] parts = line.split(separator, -1);

                require(parts.length == count, "Invalid field count");

                for (int j = 0; j < parts.length; j++) {
                    parts[j] = parts[j].trim();
                    require(!parts[j].isEmpty(), "Empty field");
                }

                action.accept(parts);

            } catch (IllegalArgumentException e) {
                warnings.add(file + ":" + (i + 1)
                        + " - " + e.getMessage() + " [" + line + "]");
            }
        }
    }

    private List<TimeSlot> parsePeriods(String value) {
        List<TimeSlot> periods = new ArrayList<>();

        if (value.equals("-")) {
            return periods;
        }

        List<String> days = Arrays.asList(
                "Mon", "Tue", "Wed", "Thu", "Fri");

        for (String period : value.split(";", -1)) {
            require(period.matches(
                            "(Mon|Tue|Wed|Thu|Fri):\\d{2}-\\d{2}"),
                    "Invalid period: " + period);

            int day = days.indexOf(period.substring(0, 3));
            int start = Integer.parseInt(period.substring(4, 6));
            int end = Integer.parseInt(period.substring(7, 9));

            require(start >= 9 && end <= 17 && start < end,
                    "Invalid time range");

            periods.add(new TimeSlot(day, start, end - start));
        }

        return periods;
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    public Map<String, Instructor> getInstructors() {
        return instructors;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<SpecialRequest> getRequests() {
        return requests;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
