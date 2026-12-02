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
                case "6":
                case "7":
                case "8":
                    System.out.println("Not implemented yet.");
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Please enter a number from 0 to 8."
                    );
            }
        }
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

        timetable.setInputWarnings(loader.getWarnings());

        System.out.println("Timetable generated successfully.");
        System.out.println("Assigned sessions: "
                + timetable.getScheduled().size());
        System.out.println("Unassigned sessions: "
                + timetable.getUnscheduled().size());
    }
}