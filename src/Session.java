public class Session {

    private String id;
    private String type;
    private int duration;
    private Course course;
    private Room room;
    private TimeSlot slot;

    public Session(String id, String type,
                   int duration, Course course) {
        this.id = id;
        this.type = type;
        this.duration = duration;
        this.course = course;
        this.room = null;
        this.slot = null;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getDuration() {
        return duration;
    }

    public Course getCourse() {
        return course;
    }

    public Room getRoom() {
        return room;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public void setSlot(TimeSlot slot) {
        this.slot = slot;
    }

    public String getRequiredRoomType() {
        if ("Laboratory".equals(type)) {
            return "Laboratory";
        }

        return "Classroom";
    }
}