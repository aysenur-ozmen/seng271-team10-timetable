import java.util.Scanner;

public class Main {

    private DataLoader loader = new DataLoader();
    private Scheduler scheduler = new Scheduler();
    private ReportWriter writer = new ReportWriter();
    private Timetable timetable;

    public static void main(String[] args) {
        Main application = new Main();
        application.showMenu();
    }

    public void showMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== TEAM 10 TIMETABLE SYSTEM ===");
            System.out.println("1. Load input data");
            System.out.println("2. Generate timetable");
            System.out.println("3. View year timetable");
            System.out.println("4. View scheduling problems");
            System.out.println("5. Modify an assignment");
            System.out.println("6. Remove an assignment");
            System.out.println("7. Create classroom request");
            System.out.println("8. Show or export results");
            System.out.println("0. Exit");
            System.out.print("Your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "0":
                    running = false;
                    System.out.println("Application closed.");
                    break;

                case "2":
                    generateTimetable();
                    break;

                case "1":
                    System.out.print("Enter data folder (data or test-data): ");
                    String directory = scanner.nextLine().trim();
                    if (loader.load(directory)) {
                        timetable = null;
                        System.out.println("Data loaded successfully.");
                        System.out.println("Courses: " + loader.getCourses().size());
                        System.out.println("Instructors: " + loader.getInstructors().size());
                        System.out.println("Rooms: " + loader.getRooms().size());
                        System.out.println("Requests: " + loader.getRequests().size());
                    } else {
                        System.out.println("Data loading failed.");
                    }

                    for (String warning : loader.getWarnings()) {
                        System.out.println(warning);
                    }
                    break;
                case "3":
                    if (timetable == null) {
                        System.out.println("Please generate a timetable first.");
                    } else {
                        System.out.print("Enter year (1-4): ");
                        String year = scanner.nextLine();

                        if (year.matches("[1-4]")) {
                            writer.showYear(timetable, Integer.parseInt(year));
                        } else {
                            System.out.println("Invalid year.");
                        }
                    }
                    break;

                case "4":
                    if (timetable == null) {
                        System.out.println("Please generate a timetable first.");
                    } else {
                        writer.showProblems(timetable);
                    }
                    break;
                case "5":
                    moveAssignment(scanner);
                    break;
                case "6":
                    removeAssignment(scanner);
                    break;
                case "7":
                    createClassroomRequest(scanner);
                    break;
                case "8":
                    if (timetable == null) {
                        System.out.println("Please generate a timetable first.");
                    } else {
                        writer.showAll(timetable);
                        writer.exportResults(timetable);
                    }
                    break;
                default:
                    System.out.println(
                            "Invalid choice. Please enter a number from 0 to 8."
                    );
            }
        }
    }

    private void moveAssignment(Scanner scanner) {
        if (timetable == null) {
            System.out.println("Please generate a timetable first.");
            return;
        }
        if (timetable.getScheduled().isEmpty()) {
            System.out.println("No assigned sessions to modify.");
            return;
        }

        writer.showAll(timetable);
        System.out.print("Session ID: ");
        String sessionId = scanner.nextLine().trim();
        Session session = timetable.getScheduled().stream()
                .filter(item -> item.getId().equalsIgnoreCase(sessionId))
                .findFirst().orElse(null);
        if (session == null) {
            System.out.println("Assigned session not found.");
            return;
        }

        System.out.print("New day (1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri): ");
        String day = scanner.nextLine().trim();
        System.out.print("New start hour (9-16): ");
        String hour = scanner.nextLine().trim();
        if (!day.matches("[1-5]") || !hour.matches("0?9|1[0-6]")) {
            System.out.println("Invalid day or start hour.");
            return;
        }

        System.out.print("New room ID: ");
        String roomId = scanner.nextLine().trim();
        Room room = loader.getRooms().stream()
                .filter(item -> item.getId().equalsIgnoreCase(roomId))
                .findFirst().orElse(null);
        if (room == null) {
            System.out.println("Room not found.");
            return;
        }

        TimeSlot slot = new TimeSlot(Integer.parseInt(day) - 1,
                Integer.parseInt(hour), session.getDuration());
        if (!timetable.move(session, slot, room)) {
            System.out.println("Move rejected. Original assignment kept.");
            for (String violation : timetable.getLastViolations()) {
                System.out.println(violation);
            }
            return;
        }

        System.out.println("Assignment moved successfully.");
        writer.showYear(timetable, session.getCourse().getYear());
    }
    private void removeAssignment(Scanner scanner) {
        if (timetable == null) {
            System.out.println("Please generate a timetable first.");
            return;
        }

        writer.showAll(timetable);
        System.out.print("Session ID to remove: ");
        String id = scanner.nextLine().trim();

        for (Session session : timetable.getScheduled()) {
            if (session.getId().equalsIgnoreCase(id)) {
                timetable.remove(session);
                System.out.println("Assignment removed successfully.");
                return;
            }
        }

        System.out.println("Assigned session not found.");
    }
    private void createClassroomRequest(Scanner scanner) {
        if (timetable == null) {
            System.out.println("Please generate a timetable first.");
            return;
        }

        var unassigned = timetable.getUnscheduled();
        if (unassigned.isEmpty()) {
            System.out.println("No unassigned sessions.");
            return;
        }

        writer.showProblems(timetable);
        System.out.print("Session ID for classroom request: ");
        String id = scanner.nextLine().trim();

        for (Session session : unassigned.keySet()) {
            if (session.getId().equalsIgnoreCase(id)) {
                String draft = writer.createEmail(session);
                System.out.println(draft);
                writer.saveEmail(session, draft);
                return;
            }
        }

        System.out.println("Unassigned session not found.");
    }
    public void generateTimetable() {

        if (loader.getCourses().isEmpty()) {
            System.out.println("Please load input data first.");
            return;
        }

        scheduler.setRequests(loader.getRequests());

        timetable = scheduler.generate(
                loader.getCourses(),
                loader.getRooms()
        );

        timetable.setRequests(loader.getRequests());
        timetable.setInputWarnings(loader.getWarnings());

        System.out.println("Timetable generated successfully.");
        System.out.println("Assigned sessions: "
                + timetable.getScheduled().size());
        System.out.println("Unassigned sessions: "
                + timetable.getUnscheduled().size());
    }
}
