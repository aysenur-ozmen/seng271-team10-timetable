import java.util.List;

public class Scheduler {
    private ConstraintChecker checker;

    public Scheduler() {
        this.checker = new ConstraintChecker();
    }

    public TimeTable generate(List<Course> c, List<Room> r) {
        TimeTable timetable = new TimeTable();
        System.out.println("Generating timetable...");
        return timetable;
    }
}