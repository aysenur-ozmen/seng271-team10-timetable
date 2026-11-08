public class SpecialRequest {

    private String id;
    private String targetId;
    private String type;
    private String value;
    private String classification;

    public SpecialRequest(String id, String targetId,
                          String type, String value,
                          String classification) {
        this.id = id;
        this.targetId = targetId;
        this.type = type;
        this.value = value;
        this.classification = classification;
    }

    public String getId() {
        return id;
    }

    public String getTargetId() {
        return targetId;
    }

    public String getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public String getClassification() {
        return classification;
    }

    public boolean isMandatory() {
        return "MANDATORY".equalsIgnoreCase(classification);
    }

    public boolean appliesTo(Session session) {
        if (session == null || targetId == null) {
            return false;
        }

        Course course = session.getCourse();

        if ("UNAVAILABLE".equalsIgnoreCase(type)) {
            return course != null
                    && course.getInstructor() != null
                    && targetId.equals(
                    course.getInstructor().getId()
            );
        }

        if ("LAB_BEFORE_THEORY".equalsIgnoreCase(type)) {
            return course != null
                    && targetId.equals(course.getCode());
        }

        return targetId.equals(session.getId());
    }
}