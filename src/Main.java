import java.util.Scanner;

public class Main {

    private DataLoader loader = new DataLoader();
    private Scheduler scheduler = new Scheduler();
    private ReportWriter writer = new ReportWriter();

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
                case "3":
                case "4":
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
        System.out.println("Timetable generation is not implemented yet.");
    }
}