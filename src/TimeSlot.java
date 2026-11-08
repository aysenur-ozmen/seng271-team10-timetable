public class TimeSlot {

    private int day;
    private int startHour;
    private int duration;

    public TimeSlot(int day, int startHour, int duration) {
        this.day = day;
        this.startHour = startHour;
        this.duration = duration;
    }

    public int getDay() {
        return day;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getDuration() {
        return duration;
    }

    public int endHour() {
        return startHour + duration;
    }

    public boolean overlaps(TimeSlot other) {
        return day == other.day
                && startHour < other.endHour()
                && other.startHour < endHour();
    }
}