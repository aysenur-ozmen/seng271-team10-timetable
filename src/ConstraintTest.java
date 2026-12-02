import java.util.List;

public class ConstraintTest {

    public static void main(String[] args) {

        Instructor a = new Instructor("I1", "Instructor A");
        Instructor b = new Instructor("I2", "Instructor B");

        Room r1 = new Room("R1", "Classroom", 50);
        Room r2 = new Room("R2", "Classroom", 50);
        Room small = new Room("R3", "Classroom", 20);
        Room lab = new Room("L1", "Laboratory", 50);

        Session s1 = new Course(
                "C1", "Course 1", 1, a, 2, 0, 40
        ).createSessions().get(0);

        Session s2 = new Course(
                "C2", "Course 2", 2, a, 2, 0, 40
        ).createSessions().get(0);

        Session s3 = new Course(
                "C3", "Course 3", 1, b, 2, 0, 40
        ).createSessions().get(0);

        Session s4 = new Course(
                "C4", "Course 4", 2, b, 2, 0, 40
        ).createSessions().get(0);

        TimeSlot slot = new TimeSlot(0, 9, 2);

        Timetable timetable = new Timetable();
        ConstraintChecker checker = new ConstraintChecker();

        check("Valid assignment",
                checker.hardViolations(
                        s1, slot, r1, timetable, null), "");

        timetable.assign(s1, slot, r1);

        check("Instructor conflict",
                checker.hardViolations(
                        s2, slot, r2, timetable, null), "HC-01");

        check("Room conflict",
                checker.hardViolations(
                        s4, slot, r1, timetable, null), "HC-02");

        check("Year-group conflict",
                checker.hardViolations(
                        s3, slot, r2, timetable, null), "HC-03");

        check("Room capacity",
                checker.hardViolations(
                        s4, slot, small, timetable, null), "HC-05");

        check("Room type",
                checker.hardViolations(
                        s4, slot, lab, timetable, null), "HC-06");

        check("Alternative time",
                checker.hardViolations(
                        s2, new TimeSlot(0, 11, 2),
                        r2, timetable, null), "");
    }

    private static void check(
            String name, List<String> errors, String rule) {

        boolean passed = rule.isEmpty()
                ? errors.isEmpty()
                : errors.stream().anyMatch(
                e -> e.startsWith(rule));

        System.out.println(name + ": "
                + (passed ? "PASS" : "FAIL"));

        System.out.println(errors);
    }
}