import java.util.List;

public class Scheduler {
    private ConstraintChecker checker;

    public Scheduler() {
        this.checker = new ConstraintChecker();
    }

    public Timetable generate(List<Course> c, List<Room> r) {
        Timetable timetable = new Timetable();
        System.out.println("Generating timetable...");
        return timetable;
    }
}